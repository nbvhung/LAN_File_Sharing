package vn.edu.lanfileshare.server.storage;

import java.io.IOException;
import java.util.*;
import vn.edu.lanfileshare.common.model.Messages.FileInfo;

/**
 * Catalog dựa trên metadata lưu ở đĩa; chỉ có file trong completed hoặc staging thì chưa đủ để tự xuất hiện trong
 * danh sách.
 */
public final class JsonFileCatalog implements FileCatalog {
    private static final System.Logger LOG = System.getLogger(JsonFileCatalog.class.getName());
    private final FileStorageService storage;
    private final JsonMetadataStore metadata;

    public JsonFileCatalog(FileStorageService storage) throws IOException {
        this.storage = Objects.requireNonNull(storage);
        metadata = new JsonMetadataStore(storage.configuration());
        listFiles(); // Kiểm tra các record đã lưu ngay lúc khởi động, không đưa record hỏng vào danh sách.
    }

    @Override
    public List<FileInfo> listFiles() throws IOException {
        List<FileInfo> result = new ArrayList<>();
        for (FileInfo file : metadata.readAll()) {
            try {
                if (storage.matches(file))
                    result.add(file);
                else
                    LOG.log(System.Logger.Level.WARNING, "Ignoring missing/changed completed file: " + file.fileId());
            } catch (IOException ex) {
                LOG.log(System.Logger.Level.WARNING, "Cannot verify completed file: " + file.fileId(), ex);
            }
        }
        result.sort(Comparator.comparing(file -> file.fileId().toString()));
        return List.copyOf(result);
    }

    /** Bên gọi truyền metadata của file theo UUID đã có; không nhận đường dẫn file từ dữ liệu mạng. */
    public void registerCompletedFile(FileInfo file) throws IOException {
        if (!storage.matches(file))
            throw new IOException("Completed file does not match metadata");
        metadata.write(file);
    }
}
