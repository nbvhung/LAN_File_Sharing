package vn.edu.lanfileshare.client.transfer;

import java.time.Duration;
import java.nio.file.Path;
import java.util.UUID;
import vn.edu.lanfileshare.common.model.Messages.FileInfo;

/**
 * Kết quả tải đã được kiểm tra và đã gửi COMPLETE cho server; giao thức v1 không có phản hồi riêng cho COMPLETE
 * này.
 */
public record DownloadResult(UUID transferId, FileInfo file, Path destination, Duration elapsedTime) {
}
