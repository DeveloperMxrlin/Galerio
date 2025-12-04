package mxrlin.galerio.controller;

import mxrlin.galerio.objects.ImageDto;
import mxrlin.galerio.objects.ImageRequest;
import mxrlin.galerio.objects.StatusDto;
import mxrlin.galerio.service.ImageIndexService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/image")
public class ImageController {

    private final ImageIndexService indexService;

    public ImageController(ImageIndexService indexService) {
        this.indexService = indexService;
    }

    @PostMapping("/images")
    public ResponseEntity<List<ImageDto>> listImages(@RequestBody ImageRequest request) {
        int startAt = request.startAt() != null ? request.startAt() : 0;
        int count = request.count() != null ? request.count() : 50;
        String directory = request.directory();
        String sort = request.sort() != null ? request.sort() : "newest";
        List<ImageDto> page = indexService.list(startAt, count, directory, sort);
        return ResponseEntity.ok(page);
    }

    @PostMapping("/directories")
    public ResponseEntity<List<Map<String, Object>>> listSubDirectories(@RequestBody(required = false) Map<String, String> body) {
        String relativePath = body != null ? body.get("path") : null;
        Path base = relativePath != null ? indexService.getRoot().resolve(relativePath).normalize() : indexService.getRoot();

        if (!base.startsWith(indexService.getRoot()) || !Files.isDirectory(base)) {
            return ResponseEntity.badRequest().build(); // Path not in root
        }

        try {
            List<Map<String, Object>> result = Files.list(base)
                    .filter(Files::isDirectory)
                    .map(p -> {
                        long imageCount = indexService.countMediaInDirectory(p);
                        Map<String, Object> map = new HashMap<>();
                        map.put("name", base.relativize(p).toString());
                        map.put("count", imageCount);
                        return map;
                    })
                    .toList();

            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/image/{id}")
    public ResponseEntity<InputStreamResource> getImage(@PathVariable String id) throws IOException {
        Path file = indexService.getPathForId(id);
        if (file == null || !Files.exists(file) || !Files.isRegularFile(file)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(file);
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        InputStreamResource resource = new InputStreamResource(Files.newInputStream(file));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFileName().toString() + "\"")
                .contentLength(Files.size(file))
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    @GetMapping("/status")
    public ResponseEntity<StatusDto> getStatus() {
        return ResponseEntity.ok(indexService.getStatus());
    }
}
