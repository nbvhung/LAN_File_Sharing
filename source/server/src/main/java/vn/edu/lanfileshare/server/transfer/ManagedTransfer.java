package vn.edu.lanfileshare.server.transfer;

import java.io.IOException;
import java.util.UUID;

/**
 * Giữ danh tính transfer khi thay kết nối TCP trong cùng tiến trình; snapshot trên đĩa không tự cho phép resume sau
 * khi restart server.
 */
public interface ManagedTransfer extends AutoCloseable {
    TransferSnapshot snapshot();

    void resume(UUID owner, UUID requestId) throws IOException;

    void interrupted() throws IOException;

    @Override
    void close() throws IOException;
}
