package vn.edu.lanfileshare.client.transfer;

import java.time.Duration;
import java.util.UUID;
import vn.edu.lanfileshare.common.model.Messages.FileInfo;

/** Chỉ trả kết quả sau khi đã kiểm tra phản hồi TRANSFER_COMPLETE của server. */
public record TransferResult(UUID transferId, FileInfo file, Duration elapsedTime) {
}
