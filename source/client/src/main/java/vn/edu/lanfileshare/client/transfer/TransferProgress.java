package vn.edu.lanfileshare.client.transfer;

import java.time.Duration;

/** Thông tin tiến độ chỉ đọc để giao diện theo dõi; callback được gọi trực tiếp trên luồng đang truyền. */
public interface TransferProgress {
    long bytesTransferred();

    long totalBytes();

    double percentage();

    Duration elapsedTime();

    double bytesPerSecond();

    TransferStatus status();
}
