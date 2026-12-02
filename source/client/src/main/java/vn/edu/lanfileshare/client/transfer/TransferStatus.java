package vn.edu.lanfileshare.client.transfer;

/** Các giai đoạn của một lượt truyền, từ khởi tạo và truyền dữ liệu đến xác minh, hoàn tất hoặc ngắt/lỗi. */
public enum TransferStatus {
    INITIALIZED, RESUMING, TRANSFERRING, VERIFYING, COMPLETED, INTERRUPTED, FAILED
}
