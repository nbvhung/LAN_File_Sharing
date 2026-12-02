package vn.edu.lanfileshare.server.cli;

import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.util.Base64;

/**
 * Chỉ mã hóa tham số dòng lệnh khi gọi Java từ PowerShell để giữ chữ có dấu; không dùng cách này trên giao thức
 * TCP.
 */
public final class CliArguments {
    private CliArguments() {
    }

    public static String[] decode(String[] arguments) throws CharacterCodingException {
        return vn.edu.lanfileshare.common.cli.CliArguments.decode(arguments);
    }
}
