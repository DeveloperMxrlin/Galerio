package mxrlin.galerio.service;

import mxrlin.galerio.objects.ImageDto;
import mxrlin.galerio.objects.ImageMeta;
import mxrlin.galerio.objects.StatusDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ImageIndexService {

    private final Logger logger = LoggerFactory.getLogger(ImageIndexService.class);
    private final Path root;

    // concurrent map id -> meta
    private final ConcurrentHashMap<String, ImageMeta> metaMap = new ConcurrentHashMap<>();

    // ordered list of IDs for paging
    private final List<String> orderedIds = new ArrayList<>();
    private final ReadWriteLock idsLock = new ReentrantReadWriteLock();

    // scanning state
    private volatile boolean scanning = false;
    private volatile Instant lastScanStart = null;
    private volatile Instant lastScanEnd = null;

    private final ExecutorService scanExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "galerio-scan");
        t.setDaemon(true);
        return t;
    });

    // supported extensions
    private static final Set<String> IMAGE_EXT = Set.of("jpg","jpeg","png","webp","gif","bmp");
    private static final Set<String> VIDEO_EXT = Set.of("mp4","mov","webm","ogv","ogg");

    public ImageIndexService(@Value("${galerio.root}") String rootDirectory) {
        this.root = Paths.get(rootDirectory);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startInitialScan() {
        scanExecutor.submit(this::scanAll);
    }

    public List<ImageDto> list(int startAt, int count, String directoryRelative, String sort) {
        List<ImageMeta> filtered;
        idsLock.readLock().lock();
        try {
            filtered = orderedIds.stream()
                    .map(metaMap::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } finally {
            idsLock.readLock().unlock();
        }

        if (StringUtils.hasText(directoryRelative)) {
            // resolve directory relative to root, normalize and filter
            Path filterRoot = root.resolve(directoryRelative).normalize();
            if (!filterRoot.startsWith(root)) return Collections.emptyList(); // avoid escaping root
            filtered = filtered.stream()
                    .filter(m -> m.path().startsWith(filterRoot))
                    .collect(Collectors.toList());
        }

        Comparator<ImageMeta> comparator;
        switch (sort.toLowerCase()) {
            case "oldest":
                comparator = Comparator.comparingLong(ImageMeta::lastModified);
                break;
            case "az":
                comparator = Comparator.comparing(m -> m.path().getFileName().toString().toLowerCase());
                break;
            case "za":
                comparator = Comparator.comparing((ImageMeta m) -> m.path().getFileName().toString().toLowerCase()).reversed();
                break;
            default:
                comparator = Comparator.comparingLong(ImageMeta::lastModified).reversed(); // default newest
        }
        filtered.sort(comparator);

        int total = filtered.size();
        if (startAt >= total) return Collections.emptyList();

        int end = Math.min(total, startAt + count);
        List<ImageMeta> page = filtered.subList(startAt, end);

        return page.stream()
                .map(ImageDto::fromMeta)
                .collect(Collectors.toList());
    }

    /**
     * Returns path for given id, or null
     */
    public Path getPathForId(String id) {
        ImageMeta m = metaMap.get(id);
        return m == null ? null : m.path();
    }

    public StatusDto getStatus() {
        try {
            long count = metaMap.size();
            FileStore store = Files.getFileStore(this.root);
            return new StatusDto(scanning, lastScanStart, lastScanEnd, count, store.getTotalSpace(), store.getUsableSpace());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Full scan implementation
     */
    private void scanAll() {
        logger.info("Start scanning for all images");
        scanning = true;
        lastScanStart = Instant.now();
        lastScanEnd = null;

        // clear current index
        metaMap.clear();
        idsLock.writeLock().lock();
        try {
            orderedIds.clear();
        } finally {
            idsLock.writeLock().unlock();
        }

        if (!Files.exists(root) || !Files.isDirectory(root)) {
            scanning = false;
            lastScanEnd = Instant.now();
            logger.error(root.toString() + " doesnt exist");
            return;
        }

        try (Stream<Path> stream = Files.walk(root)) {
            List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .filter(this::matchesMediaExtension)
                    .collect(Collectors.toList());

            for (Path p : files) {
                logger.info("Scanning " + p.toString());
                try {
                    addFileToIndex(p);
                } catch (Exception ex) {
                    // ignore individual failures but continue
                    ex.printStackTrace();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            lastScanEnd = Instant.now();
            scanning = false;
            logger.info("Successfully scanned " + metaMap.size() + " items in " + Duration.between(lastScanStart, lastScanEnd).toMillis() + "ms");
        }
    }

    private boolean matchesMediaExtension(Path p) {
        String fileName = p.getFileName().toString().toLowerCase(Locale.ROOT);
        int idx = fileName.lastIndexOf('.');
        if (idx <= 0) return false;
        String ext = fileName.substring(idx + 1);
        return IMAGE_EXT.contains(ext) || VIDEO_EXT.contains(ext);
    }

    private void addFileToIndex(Path p) throws IOException, NoSuchAlgorithmException {
        long size = Files.size(p);
        long lm = Files.getLastModifiedTime(p).toMillis();

        String baseId = sha256Hex(p.toAbsolutePath().toString() + ":" + lm + ":" + size);
        String id = baseId;

        // ensure unique id (guard against theoretical collision)
        int suffix = 0;
        while (metaMap.containsKey(id)) {
            suffix++;
            id = baseId + "-" + suffix;
        }

        ImageMeta meta = new ImageMeta(id, p, size, lm);
        metaMap.put(id, meta);

        idsLock.writeLock().lock();
        try {
            orderedIds.add(id);
        } finally {
            idsLock.writeLock().unlock();
        }
    }

    private static String sha256Hex(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public long countMediaInDirectory(Path directory) {
        try (Stream<Path> stream = Files.walk(directory)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase();
                        int dotIndex = name.lastIndexOf('.');
                        if (dotIndex == -1) return false;
                        String ext = name.substring(dotIndex + 1);
                        return IMAGE_EXT.contains(ext) || VIDEO_EXT.contains(ext);
                    })
                    .count();
        } catch (IOException e) {
            return 0;
        }
    }

    public Path getRoot() {
        return root;
    }
}
