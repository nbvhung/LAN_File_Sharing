package vn.edu.lanfileshare.client.transfer;

import java.time.Duration;

/** Tính tiến độ từ số byte đã được ACK; chỉ báo 100% sau khi server xác nhận hoàn tất. */
public record UploadProgress(long bytesTransferred, long totalBytes, double percentage, Duration elapsedTime,
        double bytesPerSecond) implements TransferProgress {
    @Override
    public TransferStatus status() {
        return percentage == 100 ? TransferStatus.COMPLETED
                : bytesTransferred == 0 ? TransferStatus.INITIALIZED : TransferStatus.TRANSFERRING;
    }
}
