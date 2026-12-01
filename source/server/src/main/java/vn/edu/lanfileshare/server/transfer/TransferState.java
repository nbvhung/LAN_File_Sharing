package vn.edu.lanfileshare.server.transfer;

/** Trạng thái transfer phía server, dùng để biết phiên đang truyền, đã hoàn tất, bị ngắt hay thất bại. */
public enum TransferState {
    INITIALIZED, TRANSFERRING, COMPLETED, INTERRUPTED, FAILED
}
