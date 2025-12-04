package mxrlin.galerio.objects;

import java.time.Instant;

public record StatusDto(boolean scanning, Instant lastScanStart, Instant lastScanEnd, long totalFiles, long totalSpace, long usableSpace) {
}
