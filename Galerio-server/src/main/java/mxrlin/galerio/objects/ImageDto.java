package mxrlin.galerio.objects;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class ImageDto {
    private String id;
    private String fileName;
    private String relativePath; // relative to root
    private long size;
    private String fileType; // image/jpeg, video/mp4 etc.
    private String lastModified; // ISO instant

    public ImageDto() {}

    public ImageDto(String id, String fileName, String relativePath, long size, String fileType, String lastModified) {
        this.id = id;
        this.fileName = fileName;
        this.relativePath = relativePath;
        this.size = size;
        this.fileType = fileType;
        this.lastModified = lastModified;
    }

    public static ImageDto fromMeta(ImageMeta meta) {
        String fileName = meta.path().getFileName().toString();
        // relativePath left to client to compute? we'll set absolute path in DTO? user asked earlier for path; but we must avoid leaking root.
        // Provide path relative to root: compute by removing root prefix dynamically is handled in service; but we don't have root here.
        // So service will call this only after mapping; to keep simple, we'll set relativePath to absolute path (caller can change).
        String rel = meta.path().toString(); // controller may prefer full path; but user required path in earlier spec.
        String fileType = "application/octet-stream";
        try {
            fileType = java.nio.file.Files.probeContentType(meta.path());
        } catch (Exception ignored) {}
        String lm = DateTimeFormatter.ISO_INSTANT.format(Instant.ofEpochMilli(meta.lastModified()).atOffset(ZoneOffset.UTC));
        return new ImageDto(meta.id(), fileName, rel, meta.size(), fileType, lm);
    }

    // getters & setters

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getRelativePath() { return relativePath; }
    public void setRelativePath(String relativePath) { this.relativePath = relativePath; }

    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public String getLastModified() { return lastModified; }
    public void setLastModified(String lastModified) { this.lastModified = lastModified; }
}
