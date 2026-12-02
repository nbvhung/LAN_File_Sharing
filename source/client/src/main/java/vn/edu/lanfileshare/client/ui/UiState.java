package vn.edu.lanfileshare.client.ui;

/** Các trạng thái giao diện dùng để hiển thị thông báo và bật hoặc tắt nút theo công việc đang chạy. */
public enum UiState {
    DISCONNECTED, DISCOVERING, CONNECTING, CONNECTED, UPLOADING, DOWNLOADING, VERIFYING, INTERRUPTED, RESUMING, COMPLETED, FAILED;

    @Override
    public String toString() {
        String text = name().toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
