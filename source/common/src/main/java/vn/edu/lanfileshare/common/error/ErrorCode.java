package vn.edu.lanfileshare.common.error;

/** Các mã lỗi gửi qua mạng được dùng thống nhất theo docs/protocol.md. */
public enum ErrorCode {
    BAD_REQUEST, UNSUPPORTED_VERSION, INVALID_FRAME, NOT_FOUND, INVALID_NAME, FILE_TOO_LARGE, SERVER_BUSY,
    OFFSET_MISMATCH, TRANSFER_NOT_FOUND, TRANSFER_CHANGED, HASH_MISMATCH, IO_ERROR, INTERNAL_ERROR
}
