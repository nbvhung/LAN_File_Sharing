package vn.edu.lanfileshare.client.transfer;

import java.time.Duration;

/** Tiến độ download tại một thời điểm, gồm số byte đã ghi, trạng thái và tốc độ cho giao diện theo dõi. */
public record DownloadProgress(long bytesTransferred, long totalBytes, double percentage, Duration elapsedTime,
        double bytesPerSecond, TransferStatus status) implements TransferProgress {
}
