package vn.edu.lanfileshare.common.protocol;

import java.io.IOException;
import vn.edu.lanfileshare.common.error.ErrorCode;

/** Lỗi kiểm tra message có thể trả về cho client, hoặc lỗi frame/phiên bản buộc phải đóng kết nối. */
public class ProtocolException extends IOException {
    private final ErrorCode code;
    private final boolean fatal;

    public ProtocolException(ErrorCode code, String message, boolean fatal) {
        super(message);
        this.code = code;
        this.fatal = fatal;
    }

    public ErrorCode code() {
        return code;
    }

    public boolean fatal() {
        return fatal;
    }
}
