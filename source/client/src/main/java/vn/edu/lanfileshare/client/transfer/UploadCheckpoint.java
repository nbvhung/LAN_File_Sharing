package vn.edu.lanfileshare.client.transfer;

import java.util.UUID;
import vn.edu.lanfileshare.common.model.Messages.FileInfo;

/** Thông tin upload đã lưu ở client để tìm lại file nguồn và hỏi server tiếp tục đúng transfer. */
public record UploadCheckpoint(int schemaVersion, UUID transferId, FileInfo file, String sourcePath, long nextOffset,
        TransferStatus status, long lastActivityTime) {
}
