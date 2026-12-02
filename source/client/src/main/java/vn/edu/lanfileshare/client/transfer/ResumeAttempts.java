package vn.edu.lanfileshare.client.transfer;

import java.io.IOException;
import vn.edu.lanfileshare.client.network.*;
import vn.edu.lanfileshare.common.error.ErrorCode;

/**
 * Phiên cũ có thể chưa nhả quyền sử dụng khi vừa ngắt socket; chỉ thử lại lỗi SERVER_BUSY này với số lần có giới
 * hạn.
 */
final class ResumeAttempts {
    @FunctionalInterface
    interface Attempt<T> {
        T run() throws IOException;
    }

    static <T> T run(TcpClient client, ReconnectPolicy policy, Attempt<T> attempt) throws IOException {
        for (int index = 1;; index++) {
            if (!client.isConnected())
                client.reconnect(policy);
            try {
                return attempt.run();
            } catch (ServerResponseException ex) {
                if (ex.code() != ErrorCode.SERVER_BUSY || index >= policy.maxAttempts())
                    throw ex;
                policy.backoff(index);
            }
        }
    }
}
