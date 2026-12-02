package vn.edu.lanfileshare.client.transfer;

import java.nio.file.Path;

/**
 * Dùng chung một số lượng khóa cố định cho các nơi đọc, ghi checkpoint trong cùng JVM để tránh đụng nhau khi thay
 * file.
 */
final class CheckpointLocks {
    private static final Object[] LOCKS = new Object[64];
    static {
        java.util.Arrays.setAll(LOCKS, i -> new Object());
    }

    static Object forPath(Path path) {
        return LOCKS[Math.floorMod(path.toAbsolutePath().normalize().hashCode(), LOCKS.length)];
    }

    private CheckpointLocks() {
    }
}
