package vn.edu.lanfileshare.client.transfer;

import java.util.UUID;
import vn.edu.lanfileshare.common.model.Messages.FileInfo;

/** Thông tin file tải dở: ID, tên đích, số byte đã ghi và hash prefix để kiểm tra trước khi tải tiếp. */
public record DownloadCheckpoint(int schemaVersion, UUID requestId, UUID transferId, FileInfo file, String targetName,
        long nextOffset, TransferStatus status, long updatedAtEpochMillis, String prefixSha256) {
}
