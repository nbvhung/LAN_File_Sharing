package vn.edu.lanfileshare.client.network;

/** Trạng thái kết nối và truyền file của TCP client để bên gọi biết đang chạy, đã ngắt hay đã hoàn tất. */
public enum ClientState {
    CONNECTED, DISCONNECTED, TRANSFERRING, INTERRUPTED, RESUMING, COMPLETED, FAILED
}
