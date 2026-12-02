package vn.edu.lanfileshare.client.discovery;

import java.net.InetAddress;
import java.util.Objects;

/** Lấy IP từ nơi gửi gói UDP và ghép với cổng TCP đã kiểm tra để xác định server. */
public record DiscoveredServer(InetAddress address, int tcpPort) {
    public DiscoveredServer {
        Objects.requireNonNull(address, "address");
        if (address.isAnyLocalAddress() || address.isMulticastAddress() || tcpPort < 1 || tcpPort > 65535) {
            throw new IllegalArgumentException("Invalid discovered endpoint");
        }
    }

    public String host() {
        return address.getHostAddress();
    }
}
