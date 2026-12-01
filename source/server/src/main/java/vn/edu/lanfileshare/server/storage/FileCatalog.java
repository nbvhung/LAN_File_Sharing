package vn.edu.lanfileshare.server.storage;

import java.io.IOException;
import java.util.List;
import vn.edu.lanfileshare.common.model.Messages.FileInfo;

/** Hợp đồng cung cấp danh sách file; chỉ trả metadata bất biến của các file đã hoàn tất. */
@FunctionalInterface
public interface FileCatalog {
    List<FileInfo> listFiles() throws IOException;

    default java.util.Optional<FileInfo> findById(java.util.UUID fileId) throws IOException {
        java.util.Objects.requireNonNull(fileId);
        return listFiles().stream().filter(file -> file.fileId().equals(fileId)).findFirst();
    }
}
