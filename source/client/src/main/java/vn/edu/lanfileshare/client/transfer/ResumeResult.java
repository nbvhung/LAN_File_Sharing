package vn.edu.lanfileshare.client.transfer;

/**
 * Số byte dữ liệu trong các frame chunk đã gửi hoặc nhận trọn vẹn ở lần thử này, không tính việc hash hay phần đầu
 * frame.
 */
public record ResumeResult<T>(T result, long resumedFromOffset, long payloadBytesThisAttempt) {
}
