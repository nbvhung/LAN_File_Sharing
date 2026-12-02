package vn.edu.lanfileshare.client.discovery;

import vn.edu.lanfileshare.common.protocol.DiscoveryProtocol;

/** Mặc định chờ 800 ms và thử ba lần theo giao thức v1; test có thể giảm thời gian để chạy nhanh hơn. */
public record DiscoveryOptions(int timeoutMillis, int attempts) {
    public DiscoveryOptions {
        if (timeoutMillis < 1 || timeoutMillis > DiscoveryProtocol.TIMEOUT_MILLIS
                || attempts < 1 || attempts > DiscoveryProtocol.MAX_ATTEMPTS) {
            throw new IllegalArgumentException("Discovery allows 1..800 ms per attempt and 1..3 attempts");
        }
    }

    public static DiscoveryOptions defaults() {
        return new DiscoveryOptions(DiscoveryProtocol.TIMEOUT_MILLIS, DiscoveryProtocol.MAX_ATTEMPTS);
    }
}
