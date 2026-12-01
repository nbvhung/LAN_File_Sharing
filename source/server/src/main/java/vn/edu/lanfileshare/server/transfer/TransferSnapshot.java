package vn.edu.lanfileshare.server.transfer;

import java.util.UUID;
import vn.edu.lanfileshare.common.model.Messages.Direction;

/** Thông tin trạng thái lưu cục bộ, không phải message TCP; không lưu đường dẫn tuyệt đối vào snapshot. */
public record TransferSnapshot(int schemaVersion, UUID transferId, UUID fileId, UUID requestId, UUID sessionId,
        String name, long size, String sha256, Direction direction, long nextOffset, TransferState state,
        long updatedAtEpochMillis, String prefixSha256) {
    public TransferSnapshot(int schemaVersion, UUID transferId, UUID fileId, UUID requestId, UUID sessionId,
            String name, long size, String sha256, Direction direction, long nextOffset, TransferState state,
            long updatedAtEpochMillis) {
        this(schemaVersion, transferId, fileId, requestId, sessionId, name, size, sha256, direction, nextOffset, state,
                updatedAtEpochMillis, null);
    }
}
