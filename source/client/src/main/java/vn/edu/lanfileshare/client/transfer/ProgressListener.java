package vn.edu.lanfileshare.client.transfer;

/**
 * Callback chạy trên luồng truyền file; không mở một lượt trao đổi mới hoặc chờ tác vụ khác trên cùng kết nối ngay
 * trong callback.
 */
@FunctionalInterface
public interface ProgressListener<P extends TransferProgress> {
    void onProgress(P progress);
}
