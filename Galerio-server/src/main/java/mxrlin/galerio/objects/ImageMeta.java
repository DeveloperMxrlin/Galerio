package mxrlin.galerio.objects;

import java.nio.file.Path;

public record ImageMeta(String id, Path path, long size, long lastModified) {
}
