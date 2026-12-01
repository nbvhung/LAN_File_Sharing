# Phân công học code và luồng phản biện — nhóm 4 người

Bản đọc code đối chiếu ngày 15/11/2026, dựa trên main `f57dc43`. Đây là phân công **người học sâu và trả lời chính**, không phải xác nhận tác giả/đóng góp cá nhân.

Nguồn đã đối chiếu: file gốc **plan-chia việc.docx** ở thư mục cha repository; AGENTS.md; source hiện tại; lịch sử bốn nhánh. Plan chỉ có TV1–TV4, không có tên/MSSV. Nhóm gán bốn tên thật vào bốn vai trò này; không suy đoán từ Git author.

## 1. Chốt lại bốn vai trò

| Người | Nhánh đối chiếu | Phần phải trả lời sâu | Điểm bắt đầu |
|---|---|---|---|
| TV1 | feature/tv1-tcp-server | Giao thức TCP, framing/JSON/binary, server socket, dispatcher, concurrency/timeout/log | ServerMain → TcpServer → ClientSession → RequestDispatcher |
| TV2 | feature/tv2-upload-server | Storage/catalog, server upload/download, SHA-256/prefix, offset, session/lease/resume | TransferCoordinator → UploadHandler/DownloadHandler → session → storage |
| TV3 | feature/tv3-client-transfer | TCP client, kiểm tra response, truyền/nhận phía client, checkpoint, reconnect/resume, callback | TcpClient → ClientConnection → UploadService/DownloadService → checkpoint |
| TV4 | feature/tv4-ui-discovery | Toàn bộ Swing/UI orchestration hiện tại, UDP hai phía, demo/QA và giải thích dữ liệu thực nghiệm | ClientSwingMain → MainFrame → ClientController; DiscoveryClient/DiscoveryServer |

**Điểm khác với plan cũ:** plan giao TV3 ghép UI, TV4 làm panel. Sau đó phân công đã được sửa trong AGENTS.md: **Swing UI và UDP thuộc TV4; TCP client/transfer thuộc TV3**. Bản học này dùng phân công cuối. TV3 vẫn cần hiểu ClientBackend/ServiceClientBackend/ProgressListener để phối hợp; TV4 phải hiểu cách gọi service nhưng không cần học lại mọi thuật toán file I/O của TV3.

**Lịch sử không bị sửa lại:** commit `ef5fb33` trên nhánh TV3 tạo giao diện Swing ban đầu; `447e178` trên TV4 tích hợp discovery/chọn server và cập nhật AGENTS.md. Khi thầy hỏi lịch sử, nói đúng hai mốc; không khẳng định TV3 chưa từng triển khai UI hoặc mọi file trong một branch chỉ do một vai trò làm.

**Học trên main hiện tại.** Các branch là mốc lịch sử, có thể thiếu những phần được tích hợp sau. Không checkout nhánh cũ để học như thể đó là phiên bản demo cuối.

## 2. Danh sách đầy đủ, không bỏ sót file

[phan-cong-file-code.csv](phan-cong-file-code.csv) có **132 file Java thực sự tồn tại: 98 main + 34 test**. Mỗi file có đúng một người học chính, tách cột main/test. Mở CSV, lọc cột role theo TV1/TV2/TV3/TV4.

| Người | Main Java | Test Java | Ghi chú |
|---|---:|---:|---|
| TV1 | 19 | 8 | Bao gồm MultiClientIntegrationTest vì người này giải thích concurrency server |
| TV2 | 19 | 8 | Ít file nhưng session/storage/lease là phần thuật toán dày |
| TV3 | 29 | 10 | Nhiều DTO/progress/result nhỏ; trọng tâm service và checkpoint |
| TV4 | 31 | 8 | Nhiều panel/model; trọng tâm controller/EDT và discovery |

Số file không phải thước đo khối lượng. “Học chính” nghĩa là giải thích được luồng, điều kiện và lỗi của file; không yêu cầu thuộc từng dòng. Các bảng tiếp theo chỉ ra thứ tự ưu tiên. Test được dùng để học expected behavior; lượt lập tài liệu này không chạy lại test và không tạo kết quả benchmark mới.

Quy ước đường dẫn trong bảng:
- C = `source/common/src/main/java/vn/edu/lanfileshare/common/`.
- S = `source/server/src/main/java/vn/edu/lanfileshare/server/`.
- K = `source/client/src/main/java/vn/edu/lanfileshare/client/`.
- Test tương ứng dưới module `src/test/java/vn/edu/lanfileshare/`.
- CSV ghi **đường dẫn đầy đủ** để mở đúng file, kể cả các file trùng tên CliArguments.java.

## 3. Kiến thức cả bốn người đều phải biết

Trước khi học riêng, cùng đọc root README và [docs/protocol.md](protocol.md). Sau đó cùng mở [Messages.java](../source/common/src/main/java/vn/edu/lanfileshare/common/model/Messages.java), [MessageType.java](../source/common/src/main/java/vn/edu/lanfileshare/common/protocol/MessageType.java), [FrameCodec.java](../source/common/src/main/java/vn/edu/lanfileshare/common/protocol/FrameCodec.java).

Mỗi người cần trả lời được:
1. Server bind 0.0.0.0; client cùng máy dùng 127.0.0.1; client khác dùng IP LAN thật của server. TCP 49000, UDP 49001 là mặc định có thể đổi.
2. TCP là byte stream: một send/write không tương ứng một read. Frame có 4 byte length big-endian, 1 byte type, rồi payload. Length tính type nhưng không tính bốn byte header.
3. Control JSON có protocolVersion/requestId; FILE_CHUNK là binary, không phải JSON/base64 file.
4. Phân biệt **requestId** (lượt request/response), **sessionId** (kết nối server), **transferId** (lần truyền có thể nối lại), **fileId** (file trong catalog). Resume giữ transferId/fileId, đổi sessionId và requestId.
5. ACK nextOffset là byte đầu tiên bên nhận **chưa ghi xong**, không phải số thứ tự packet TCP. ACK ứng dụng không thay thế TCP reliability; nó chốt tiến độ ghi/checkpoint để resume.
6. Upload: server verify và gửi COMPLETE; download: client verify/publish rồi gửi COMPLETE về server. Không có thêm ACK completion riêng từ server cho download.
7. File đang dở không được publish trong LIST_FILES. Download không ghi đè file có sẵn.
8. Resume không qua server restart; metadata trên đĩa không đồng nghĩa khôi phục registry/lease trong RAM.
9. UDP chỉ tìm endpoint, file luôn qua TCP. Discovery thất bại vẫn nhập IP trực tiếp.
10. EDT vẽ/nhận sự kiện, worker làm I/O/hash; không đọc socket trên EDT.

Ví dụ phải tự giải thích: file dài 150000 bytes, chunk tối đa 65536 → ACK 65536, 131072, 150000; chunk cuối 18928 bytes. Nếu ngắt sau ACK 131072 thì phần chưa truyền còn 18928 bytes. File rỗng không gửi FILE_CHUNK nhưng vẫn có READY và completion theo đúng chiều.

```mermaid
flowchart LR
  U["TV4: MainFrame / ClientController"] --> A["TV4: ServiceClientBackend"]
  A --> C["TV3: TcpClient + client transfer"]
  C <-->|"TV1: framing / DTO"| N["TV1: TcpServer / ClientSession / Dispatcher"]
  N --> T["TV2: TransferCoordinator + handlers"]
  T --> D["TV2: sessions / storage / catalog"]
  U --> DC["TV4: DiscoveryClient"]
  DC <-->|UDP| DS["TV4: DiscoveryServer"]
```

## 4. TV1 — Protocol và TCP server core

**Câu giới thiệu:** “Tôi phụ trách cách hai đầu đóng gói/đọc message và server tiếp nhận, điều phối, giới hạn tài nguyên cho nhiều kết nối.”

### Đọc theo thứ tự

| Thứ tự | File chính | Phải chỉ được điều gì |
|---|---|---|
| 1 | C/model/Messages.java; C/protocol/MessageType.java; C/error/ErrorCode.java | DTO từng message, hướng gửi, ID, lỗi |
| 2 | C/protocol/Frame.java; FrameCodec.java | readInt/readUnsignedByte/readFully; kiểm tra length trước cấp phát; flush; EOF giữa frame |
| 3 | C/protocol/ControlCodec.java; MessageValidator.java | UTF-8 JSON, validate field/type/version/UUID, requestId, giới hạn control payload |
| 4 | C/protocol/FileChunk.java; FileChunkCodec.java; ProtocolException.java | Header chunk 28 bytes = 16 + 8 + 4; offset/dataLength hợp lệ; fatal vs nonfatal |
| 5 | S/ServerMain.java | Đọc cấu hình, tạo storage/catalog/coordinator/dispatcher/server, UDP optional, shutdown hook |
| 6 | S/network/TcpServer.java | Constructor bind; serve/accept; workers; rejection; close/statistics |
| 7 | S/network/ClientSession.java; SessionContext.java | Một reader/socket, vòng đọc frame/dispatch, writer synchronized, counters/log và finally cleanup |
| 8 | S/network/RequestDispatcher.java | LIST_FILES tự xử lý; transfer frame chuyển cho TransferService; kiểm tra request và mapping lỗi |
| 9 | S/network/SocketDeadline.java | Deadline tuyệt đối của frame/write, không chỉ timeout mỗi read |
| 10 | C/io/PayloadMetrics.java; C/cli/CliArguments.java; S/cli/CliArguments.java | Đếm payload thực; base64-args chỉ là vận chuyển tham số launcher, không phải wire file transfer |

Cùng đọc interface S/storage/FileCatalog.java và S/transfer/TransferService.java để biết ranh giới TV2; không cần thuộc thuật toán promote/hash.

### Luồng TV1 phải kể được

**Khởi động:** run-server.ps1 → ServerMain.main → new TcpServer(bind, port, maxConnections, timeout, dispatcher) → ServerSocket.bind → serve() → accept() → cấu hình socket → workers.execute(ClientSession). Trong production main gọi **serve()**; **start()** là cách chạy accept loop trên thread riêng, thường được test/nhúng dùng.

**LIST_FILES:** TcpClient gửi frame → ClientSession.run → FrameCodec.read → SessionContext.received → RequestDispatcher.dispatch → decodeList → FileCatalog.listFiles (TV2) → encode FILE_LIST giữ requestId → SessionContext.send → FrameCodec.write.

**Transfer:** Dispatcher validate request → TransferService.handle/TransferCoordinator (TV2). TV1 không tự ghi từng chunk vào .part trong ClientSession.

**Ngắt/lỗi:** EOF/timeout/framing lỗi → catch/finally của ClientSession → dispatcher.disconnected(session.id) → coordinator giải phóng transfer lease (TV2) → onClosed thu hồi socket khỏi tập đang hoạt động.

### Câu hỏi phản biện và ý trả lời

- “TCP đã tin cậy, sao cần framing?” — TCP không giữ message boundary; readFully giúp đọc đủ payload đã định độ dài.
- “Vì sao không đọc một lần read(byte[])?” — Có thể nhận một phần hoặc nhiều message ghép trong stream.
- “Vì sao 1 MiB frame nhưng chunk chỉ 64 KiB?” — Hai giới hạn khác nhau; header chunk 28 bytes, type 1 byte; control JSON cũng có giới hạn riêng 64 KiB.
- “Nhiều client có bị tuần tự hết?” — Mỗi connection được worker riêng trong pool giới hạn; request trong **một** connection tuần tự. Pool dùng SynchronousQueue, không đẩy vô hạn request vào queue.
- “Vượt maxConnections?” — Admission bị reject; nhánh overload có giới hạn/deadline, cố đọc request hợp lệ và gửi SERVER_BUSY tương quan rồi đóng; không hứa mọi peer đều nhận được ERROR.
- “SO_TIMEOUT đủ chống slow-drip chưa?” — Không; peer gửi từng ít byte có thể kéo dài tổng thời gian, nên SocketDeadline đóng socket khi hết deadline tuyệt đối.
- “LIST_FILES lớn quá?” — Control JSON tối đa 64 KiB; trả SERVER_BUSY, không cắt JSON hoặc bỏ bớt file âm thầm.

### Test và bài tập

Đọc FrameCodecTest, StrictProtocolTest, ControlAndChunkTest, TcpServerTest, ProtocolSessionTest, RobustnessTest; thêm **client/MultiClientIntegrationTest** để thấy barrier, server statistics, overload/isolation. CSV có đủ tám file test chính của TV1, gồm server/cli/CliArgumentsTest.

Tự làm: vẽ bytes của một LIST_FILES và một chunk 3 bytes; giải thích các nhánh length âm/quá lớn/type lạ; mở ba client rồi chỉ rõ socket/session nào có thể bị đóng mà accept loop vẫn sống.

## 5. TV2 — Storage, truyền file và resume phía server

**Câu giới thiệu:** “Tôi phụ trách dữ liệu server: file nào được công bố, chunk được ghi ở offset nào, kiểm tra toàn vẹn và nối lại một phiên truyền đã gián đoạn.”

### Đọc theo thứ tự

| Thứ tự | File chính | Phải chỉ được điều gì |
|---|---|---|
| 1 | S/storage/StorageConfiguration.java; FileStorageService.java | root/completed/metadata/staging, đường dẫn UUID, validateMetadata, openCompleted, verifyAndPromote |
| 2 | S/storage/FileCatalog.java; JsonFileCatalog.java; JsonMetadataStore.java | Interface/findById, đọc JSON, validate/rehash completed, registerCompletedFile, atomic metadata update |
| 3 | S/transfer/TransferService.java; ManagedTransfer.java; TransferState.java; TransferSnapshot.java | Contract dispatcher, trạng thái và snapshot; không lẫn session object với sessionId |
| 4 | S/transfer/TransferCoordinator.java | Routing UPLOAD/DOWNLOAD/RESUME_QUERY, một active transfer/socket, owners map, janitor |
| 5 | S/transfer/UploadHandler.java; TransferSession.java | initialize/chunk/finish; append/persist; duplicate/gap/overlap; complete/fail/interrupted |
| 6 | S/transfer/DownloadHandler.java; DownloadSession.java | initialize/acknowledge/completed; awaitingOffset, ACK đầu tiên và một chunk chưa ACK |
| 7 | S/transfer/TransferSessionManager.java; TransferStateStore.java | register/owns/claim/release/purgeExpired; lease/TTL; per-entry và striped locks |
| 8 | C/io/FileHashes.java; PrefixHash.java | SHA-256 toàn file và hash prefix để kiểm tra part khi resume |
| Sau | S/storage/StorageMain.java | CLI quản trị/seed storage; không phải main của TCP server |

Cùng đọc Messages và FileChunkCodec (TV1), UploadService/DownloadService (TV3) ở mức đối chiếu message; không học server tách rời phía gửi/nhận.

### Ba luồng quan trọng

**Upload server:**
1. Dispatcher → TransferCoordinator.handle → UploadHandler.initialize.
2. Tạo TransferSession và UUID; tạo part/snapshot → manager.register → TRANSFER_READY offset 0.
3. FILE_CHUNK → UploadHandler.chunk kiểm tra ownership, transferId, offset và size.
4. TransferSession.append ghi channel, cập nhật prefix/nextOffset và persist; xong mới gửi ACK.
5. Đủ size → UploadHandler.finish → đóng channel → storage.verifyAndPromote → catalog.registerCompletedFile → transfer.completed → TRANSFER_COMPLETE.
6. Hash mismatch → failed, xóa part hỏng, ERROR; không đăng ký catalog.

**Download server:** DOWNLOAD_INIT → catalog.findById → openCompleted → DownloadSession → READY → **chờ ACK 0** → DownloadSession.acknowledge trả Optional<FileChunk> → gửi một chunk → chờ ACK đúng awaitingOffset → ... → ACK đủ size chưa đồng nghĩa hoàn tất → nhận client TRANSFER_COMPLETE hợp lệ → completed.

**Resume server:** ClientSession cleanup cũ → coordinator.disconnected → handler.disconnected → manager.release → interrupted, owner=null. Connection mới RESUME_QUERY → manager.claim kiểm tra ID/metadata/TTL/terminal/owner → session.resume → handler.resume gửi READY. Upload lấy offset server đã lưu; download chờ ACK đầu tiên của receiver để chọn offset tiếp tục. Lease cũ chưa nhả có thể trả SERVER_BUSY.

### Câu hỏi phản biện và ý trả lời

- “Vì sao không dùng tên file làm path?” — Tên chỉ là metadata basename được validate; UUID xác định slot lưu; tránh traversal và xung đột tên.
- “.part có bị LIST_FILES thấy không?” — Catalog đọc record metadata completed hợp lệ và kiểm tra bytes; không publish chỉ vì scan thấy part/file lạ.
- “Nhận lại chunk cũ thì sao?” — Chunk nằm hoàn toàn trước nextOffset chỉ ACK lại; chunk chồng lấn, nhảy offset hoặc vượt size bị từ chối.
- “ACK gửi trước hay sau ghi?” — Sau dữ liệu và snapshot mức ứng dụng; không cam kết fsync/chống mất điện.
- “Tại sao cần hash prefix khi đã có SHA toàn file?” — Toàn file kiểm chứng completion; prefix phát hiện bytes part đã ghi bị thay đổi trước khi tiếp tục. Tail chưa commit được truncate về offset đã chốt.
- “Hai client cùng resume một transfer?” — manager.claim kiểm tra/đổi owner dưới khóa entry; chỉ một claim thắng. Disconnect cũ không được nhả lease của owner mới.
- “Restart server có resume được không?” — Không trong scope hiện tại; snapshot trên disk không tự được nạp thành session/registry hợp lệ.
- “SHA-256 có mã hóa/xác thực người gửi không?” — Không; ở đây kiểm tra toàn vẹn theo metadata, không thay TLS/authentication.

### Test và bài tập

Test chính: JsonFileCatalogTest, CatalogConcurrencyTest, TransferSessionTest, DownloadSessionTest, TransferSessionManagerTest, TransferManagerConcurrencyTest, FileHashesTest, PrefixHashTest. Đọc chéo client/ResumableTransferIntegrationTest cùng TV3 để thấy byte trước/sau, prefix/expiry/claim và server restart.

Tự làm: vẽ snapshot upload sau 2 chunk; chỉ rõ part/catalog khi ngắt, khi hash sai, khi complete. Giải thích tại sao hai thread xử lý hai file không cần một global lock giữ suốt việc hash/truyền.

## 6. TV3 — TCP client, transfer và checkpoint phía client

**Câu giới thiệu:** “Tôi phụ trách phía client giao tiếp server, gửi/nhận bytes theo hợp đồng, kiểm tra response và lưu tiến độ để reconnect/resume.”

### Đọc theo thứ tự

| Thứ tự | File chính | Phải chỉ được điều gì |
|---|---|---|
| 1 | K/network/TcpClient.java | connect, listFiles, exchange/transfer, perform, reconnect, disconnect, interruptConnection, state |
| 2 | K/network/ClientConnection.java; ClientState.java; ServerResponseException.java; TransferFailures.java | send/receive, validate response/requestId, ERROR thành exception, interrupted vs failed |
| 3 | K/transfer/UploadService.java | uploadFile → upload; hash source, INIT/READY, đọc chunk, chờ ACK, checkpoint, COMPLETE validation |
| 4 | K/transfer/DownloadService.java; DownloadFile.java | validateDestination, downloadFile → download, ACK/part/write, verifyAndPublish, completed/abort |
| 5 | K/transfer/UploadCheckpoint.java; UploadCheckpointStore.java; DownloadCheckpoint.java; CheckpointLocks.java | Metadata local, save/load atomic, lock theo path, path/size/prefix/expiry checks |
| 6 | K/network/ReconnectPolicy.java; K/transfer/ResumeAttempts.java; ResumeResult.java; TransferInterruptedException.java | Retry hữu hạn/backoff, retry SERVER_BUSY do lease cũ; id/checkpoint/offset trong exception/result |
| 7 | K/transfer/ProgressListener.java; TransferProgress.java; UploadProgress.java; DownloadProgress.java; TransferStatus.java; TransferResult.java; DownloadResult.java | Callback chạy trên transfer worker; progress vs confirmed completion; elapsed/bytes/status |
| 8 | K/ClientMain.java; UploadMain.java; DownloadMain.java; ResumeDemoMain.java; ResumeUploadMain.java; ResumeDownloadMain.java | CLI entry points, cấu hình host/port/checkpoints, cắt socket thật và tiếp tục |

Đọc chéo **K/ui/ClientBackend.java, ServiceClientBackend.java**: TV4 sở hữu/học chính adapter hiện tại, TV3 phải biết service được gọi thế nào và callback có ý nghĩa gì.

### Các luồng phải kể được

**Connect/LIST:** TcpClient.connect → Socket.connect/setSoTimeout/setTcpNoDelay → listFiles → exchange → ClientConnection.send(LIST_FILES) → receive(expectedRequestId) → validate FILE_LIST → trả DTO. Lưu ý isConnected chỉ kiểm tra socket local chưa đóng, không phải phép đo chắc chắn peer vẫn sống.

**Upload client:** UploadService.uploadFile validate regular/readable/size/name → FileHashes.sha256 trên channel → reset position → client.transfer → INIT → kiểm metadata READY → lưu checkpoint → đọc tối đa 64 KiB → gửi chunk → kiểm ACK transferId/nextOffset → cập nhật checkpoint → ... → kiểm TRANSFER_COMPLETE metadata → completed/result.

**Download client:** DownloadService.downloadFile validate đích → client.transfer → DOWNLOAD_INIT → kiểm READY → DownloadFile tạo part/checkpoint → ACK 0 → receive chunk → DownloadFile.write ghi bytes/prefix/checkpoint → ACK offset → ... → verifyAndPublish → gửi COMPLETE → xóa checkpoint → trả DownloadResult. Publish dùng hard link cùng thư mục để không ghi đè file đích được tạo trong lúc download.

**Ngắt và resume:** Lỗi socket sau khi đã có transfer → lưu checkpoint INTERRUPTED, ném TransferInterruptedException có ID/path/offset. resumeUpload load checkpoint, kiểm source size/hash rồi RESUME_QUERY; source.position theo READY server. resumeDownload load/check part local, RESUME_QUERY, ACK offset receiver đã ghi rồi nhận tiếp. ReconnectPolicy hữu hạn; ResumeAttempts chỉ retry lỗi nghiệp vụ SERVER_BUSY theo chính sách, không retry mù hash/metadata sai.

### Điểm giao TV3–TV4 rất dễ bị hỏi

TcpClient.exchange/transfer giữ synchronized monitor cho cả multi-frame operation. Nếu EDT hoặc thread điều khiển gọi disconnect synchronized để ngắt một receive đang giữ monitor thì có thể phải chờ operation. Vì vậy GUI control thread gọi **interruptConnection() không synchronized**, đóng socket để receive đang chờ thoát; transfer worker tự cập nhật state/checkpoint trong nhánh lỗi. TV3 giải thích cơ chế socket/lock, TV4 giải thích EDT/control/worker.

### Câu hỏi phản biện và ý trả lời

- “Vì sao không readAllBytes cả file?” — Streaming bằng buffer/chunk giới hạn, không giữ file 100 MiB trong một mảng.
- “Sao chờ ACK từng chunk?” — Protocol stop-and-wait, kiểm tiến độ bên nhận; đơn giản resume nhưng có giới hạn throughput.
- “READY/COMPLETE đúng type là đủ chưa?” — Chưa; phải khớp ID/direction/size/hash/name/offset theo loại response.
- “Download nhận đủ bytes đã thành công chưa?” — Chưa; phải verify hash và publish thành công, sau đó COMPLETE/cleanup.
- “Sao không Files.move ATOMIC_MOVE thẳng vào destination?” — Một số provider có thể thay đích tồn tại; hard link tạo publication độc quyền, thất bại nếu destination có sẵn.
- “Callback progress có thể sửa Swing component trực tiếp không?” — Không, callback chạy trên transfer thread; UI phải post về EDT.
- “Có tự resume bất cứ lỗi nào không?” — Không; người dùng chọn Resume trong GUI; policy có giới hạn, source/checkpoint phải hợp lệ, session server vẫn tồn tại.

### Test và bài tập

Test chính: TcpClientTest, ReconnectPolicyTest, FileListingIntegrationTest, UploadIntegrationTest, DownloadIntegrationTest, UploadResponseValidationTest, DownloadResponseValidationTest, ResumableTransferIntegrationTest, DownloadFileTest, UploadCheckpointStoreTest.

Tự làm: dùng ResumeDemoMain/run-resume-demo.ps1, giải thích before + after = size và offset bắt đầu của mỗi chiều. Với một file đích đã tồn tại, chỉ ra validation từ chối trước request hoặc publication thất bại an toàn nếu đích xuất hiện muộn.

## 7. TV4 — Swing, UDP, QA và demo

**Câu giới thiệu:** “Tôi phụ trách luồng tương tác Swing, cách bảo đảm UI phản hồi khi truyền file, tìm server qua UDP và trình bày bằng chứng kiểm thử/demo.”

### Đọc theo thứ tự

| Thứ tự | File chính | Phải chỉ được điều gì |
|---|---|---|
| 1 | K/ui/ClientSwingMain.java; MainFrame.java | Khởi tạo backend ngoài EDT; invokeLater dựng UI; listener từng nút gọi controller/chooser |
| 2 | K/ui/ClientController.java | connect/refresh/upload/download/resume/discover/cancelDiscovery/disconnect/close; execute/post/ProgressPump |
| 3 | K/ui/ClientBackend.java; ServiceClientBackend.java; ClientView.java | Contract tách UI khỏi I/O; adapter gọi TV3; view chỉ nhận state/log/notice |
| 4 | K/ui/UiState.java; UiSnapshot.java; TransferItem.java; Endpoint.java; ErrorMessages.java | State/UI snapshot, rowId vs transferId, endpoint gốc khi resume, chuyển exception thành thông báo |
| 5 | K/ui/ConnectionPanel.java; ServerFilePanel.java; TransferPanel.java; LogPanel.java | Control nào enable/disable theo state; dữ liệu nào hiển thị; không đặt TCP loop trong panel |
| 6 | K/ui/FileTableModel.java; TransferTableModel.java; UiFormat.java; UiTheme.java; DownloadFileName.java | Table data, format, appearance, gợi ý basename an toàn; ưu tiên sau controller |
| 7 | C/protocol/DiscoveryProtocol.java; S/discovery/DiscoveryConfiguration.java; DiscoveryServer.java | Schema request/response, packet size/nonce/port; bind DatagramSocket, receive/reply/close |
| 8 | K/discovery/DiscoveryClient.java; BroadcastTargets.java; DiscoveryTarget.java; DiscoveryOptions.java; DiscoveredServer.java | Interface/broadcast, retries và deadline, source IP, dedup, cancel |
| 9 | K/ui/ServerDiscovery.java; ServiceServerDiscovery.java; K/DiscoveryMain.java | Adapter lifecycle search; Cancel chỉ đóng UDP hiện tại; CLI discover không auto-connect |

### Luồng người dùng → service → UI

**Connect/Upload:** MainFrame action listener trên EDT → ClientController.connect/upload → kiểm tra state/busy, begin → execute đẩy task sang worker → ServiceClientBackend → TcpClient/UploadService (TV3) → callback → ProgressPump.accept giới hạn tần suất update → post bằng SwingUtilities.invokeLater → MainFrame.render/table/progress/log trên EDT. Chỉ khi service trả thành công, controller mới chốt Completed/100%; upload có refresh LIST_FILES sau đó.

**Không treo UI:** Một executor worker sở hữu service operations, một executor control xử lý ngắt/cancel. State trình bày thuộc EDT. ProgressPump gom cập nhật khoảng 80 ms, chặn progress callback hiển thị completed quá sớm. available/busy không cho bấm chạy transfer thứ hai đồng thời trong cùng GUI.

**Disconnect/Resume:** Bấm Disconnect khi busy → control gọi backend.interrupt → client.interruptConnection (TV3) → worker đang receive thoát → TransferInterruptedException → controller giữ transferId/checkpoint/offset trên TransferItem, hiện Interrupted. Connect cùng endpoint → chọn đúng row → resume → adapter chọn upload/download resume TV3. rowId là ID dòng UI, khác transferId trên protocol.

**Discovery:**
1. Nút Discover → ClientController.discover, validate UDP port; worker → ServiceServerDiscovery.discover.
2. BroadcastTargets.forPort lấy đích theo interface → DiscoveryClient.discover mở DatagramSocket, setBroadcast, tạo nonce 16 bytes → 32 hex.
3. Gửi LANFS_DISCOVER/1 nonce tới UDP port; DiscoveryServer.receive parse request → LANFS_HERE/1 nonce tcpPort trả về địa chỉ nguồn yêu cầu.
4. Client parse response đúng nonce/version/port, lấy IP từ packet.getAddress, dedup endpoint và trả danh sách.
5. Controller/render hiển thị danh sách; **chọn một server không tự connect**; người dùng bấm Connect.
6. Cancel → control → ServiceServerDiscovery.cancel → đóng socket search để unblock receive. Guard cancellation tránh Cancel cũ đóng nhầm search mới. TCP không bị đóng chỉ vì hủy UDP.

### Câu hỏi phản biện và ý trả lời

- “Vì sao tách MainFrame và ClientController?” — View ghép panel/chooser; controller điều phối state; backend adapter gọi service; có thể test controller với view/backend kiểm soát được.
- “SwingWorker ở đâu?” — Bản hiện tại dùng ExecutorService + SwingUtilities.invokeLater, không nói đang dùng SwingWorker chỉ vì plan có nhắc lựa chọn đó.
- “Sao discovery dùng UDP?” — Tìm endpoint qua broadcast không cần TCP connection có sẵn; trả về TCP port; file không truyền bằng UDP.
- “UDP không tin cậy thì xử lý thế nào?” — Retry/timeout hữu hạn, mặc định 800 ms × 3; kiểm nonce/version, giới hạn packet; nhập IP dự phòng.
- “Flood packet có làm tìm vô hạn?” — Deadline tính bằng nanoTime theo attempt, không reset mỗi packet; polling nhiều interface chia sẻ một deadline.
- “Cancel discovery có làm đứt transfer?” — Adapter đóng socket UDP của search, không đóng TCP; UI còn hạn chế discovery khi đang connected.
- “Cùng Wi-Fi sao không connect?” — Kiểm IP adapter thật, server bind, TCP port, firewall và client isolation. Ping fail không tự chứng minh TCP fail; dùng Test-NetConnection.
- “Có benchmark runner Java ở đâu?” — Checkout main này chưa có source đó. Đọc dữ liệu thật/README experiments và nói đúng giới hạn, không chỉ vào .gitkeep rồi gọi là implementation.

### Test, số liệu và bài tập

Test chính: DiscoveryProtocolTest, DiscoveryServerTest, DiscoveryIntegrationTest, UiModelsTest, ClientControllerIntegrationTest, DesktopSmokeTest, DiscoveryUiModelsTest, DiscoveryControllerIntegrationTest. MultiClientIntegrationTest đọc thêm cùng TV1 để hiểu QA, không chỉ nhớ con số client.

Công cụ hỗ trợ cần hiểu mục đích/giới hạn, không học thuộc: source/experiments/tools/validate_release.py và smoke_swing_launcher.py. Chúng là helper kiểm chứng, không phải production transfer/benchmark algorithm.

Mở source/experiments/README.md, statics/results/phase09-benchmark-localhost.csv, CSV batch/resource và docs/release-review.md. Dữ liệu lưu hiện tại là lịch sử 179 samples/43 batches, chưa đủ matrix; không phải kết quả LAN đã xác minh. Nói rõ công thức MiB/s = payloadBytes / 1048576 / elapsedSeconds; mỗi client có elapsed riêng, aggregate batch dùng makespan. Hash true không biến localhost thành LAN. Không khẳng định có số liệu mới chỉ vì đã demo hoặc đã kết nối hai máy.

Tự làm: chỉ đường nút Upload tới callback cập nhật progress; vừa truyền vừa resize cửa sổ; Cancel một lần discovery rồi tìm lại; demo nhập IP trực tiếp khi UDP không thấy server.

## 8. Phối hợp khi thầy hỏi một luồng hoàn chỉnh

| Câu hỏi | Trả lời chính | Người bổ sung |
|---|---|---|
| Một click Upload đi qua những lớp nào? | TV4: UI/controller/adapter | TV3: sender; TV1: frame/dispatch; TV2: receiver/storage |
| Vì sao resume không hỏng hoặc gửi lại cả file? | TV2 + TV3 | TV1: message/correlation; TV4: giữ trạng thái/endpoint |
| Nhiều client có tranh chấp file không? | TV1: pool/socket; TV2: UUID/lease/locks | TV3: mỗi connection tuần tự; TV4: test/demo |
| Vì sao GUI không treo khi server không trả lời? | TV4: EDT/worker/control | TV3: socket timeout/interrupt; TV1: server deadline |
| File completed được kiểm chứng ở đâu? | TV2: upload server; TV3: download client | TV4: chốt Completed sau result, không dựa progress |
| Discovery có liên quan TCP thế nào? | TV4 | TV1: bind/listen/port, fallback |
| Tốc độ và test chứng minh điều gì? | TV4 | TV1/TV2/TV3 chỉ đúng test/assertions của phần mình |

Bài tập cả nhóm: mở cùng một source main. TV4 nói đến ServiceClientBackend thì giao lời cho TV3; TV3 đến FrameCodec thì TV1 giải thích framing; TV1 đến TransferCoordinator thì TV2 giải thích ghi/checkpoint/hash. Sau đó đi ngược response về UI. Làm cả upload và download; không dùng một flow upload thay cho mọi chiều.

## 9. Đọc lịch sử Git để tự tìm quyết định thiết kế

| Vai trò | Commit tiêu biểu đã đối chiếu | Cách đọc đúng |
|---|---|---|
| TV1 | e9b7e69, 9ff23f1, 4140cc3 | Foundation, hardening concurrency/deadline, rồi formatting; không chỉ đọc commit tip là formatting |
| TV2 | be35200, f5dd345, 05c0f30 | Catalog → upload/hash → resume/session; có sửa phối hợp client ở commit resume |
| TV3 | 1e84315, ef5fb33 | Download client/server integration; UI ban đầu trong lịch sử, ownership cuối hiện là TV4 |
| TV4 | 9cd2d9b, 447e178 | UDP discovery → gắn discovery/chọn endpoint vào Swing và sửa ownership |

Lệnh đọc, không làm thay đổi working tree:
```powershell
git log --oneline --all --decorate
git show --stat 05c0f30
git show 447e178 -- source/client/src/main/java/vn/edu/lanfileshare/client/ui/ClientController.java
```

Branch chứa các commit/merge kế thừa, không coi toàn bộ diff của branch là bằng chứng người đó viết tất cả. Khi nói đóng góp thực tế, dùng commit/path và xác nhận của thành viên; bảng này phục vụ học/đối chiếu.

## 10. Cách học để có thể phản biện

Mỗi người học theo bốn vòng, không đọc thư mục ngẫu nhiên:
1. **Hợp đồng chung:** vẽ frame/DTO, bốn ID, upload/download/ACK/resume; mỗi người tự kể 3 phút không nhìn README.
2. **Happy path của mình:** theo thứ tự bảng, đặt breakpoint hoặc đánh dấu method; ghi “input → kiểm tra → thay đổi state → output” cho từng bước.
3. **Failure path:** chọn ít nhất ba case: sai offset/hash, mất socket, file đích tồn tại/không có quyền, timeout hoặc UDP không trả lời; mở test tương ứng và chỉ assertion.
4. **Phản biện chéo:** đổi câu hỏi; người không sở hữu vẫn kể được tổng quan, người sở hữu mở đúng method để chứng minh.

Mỗi người chuẩn bị một trang riêng: sơ đồ gọi hàm, 5–8 file trọng tâm, 3 invariant, 3 lỗi, 1 test, 1 giới hạn thực tế. Các model/helper nhỏ tra trong CSV khi cần.

**Tiêu chí đã học xong:** tự demo được phần mình; giải thích một happy path và một failure path bằng code; phân biệt điều đã triển khai với hướng phát triển; không cần học thuộc mọi dòng. Có thể chạy lại ./build.ps1 test khi nhóm muốn thực hành; guide này không thay thế kết quả thực thi mới.

## 11. Những điều không được nói sai khi vấn đáp

- Toàn bộ file đều JSON/base64 — sai: chunk binary; base64-args chỉ dành cho launcher local.
- TCP đảm bảo một read nhận trọn message — sai.
- Có ACK đủ size là đã verify xong — sai.
- Upload và download có cùng bên gửi COMPLETE — sai.
- Resume chỉ là reconnect rồi truyền lại từ đầu — sai.
- Server restart vẫn resume được vì có JSON snapshot — chưa triển khai.
- SHA-256 là mã hóa hoặc xác thực người gửi — sai.
- UI hiện dùng SwingWorker — không đúng implementation ExecutorService hiện tại.
- UDP discovery thành công nghĩa là TCP/file transfer chắc chắn thành công — sai; còn firewall/bind/port/availability.
- Benchmark Java/HTTP đã đầy đủ trong source hiện tại — sai với checkout được đối chiếu.
- Mỗi file branch là công của một người duy nhất — không suy ra được từ tên branch.
- Comment ghi “Phase 3” nghĩa là bản hiện tại chưa resume — không suy ra như vậy. Ví dụ UploadHandler còn Javadoc lịch sử nhưng đã có resume(), được TransferCoordinator/TransferSessionManager gọi; đọc implementation và test hiện tại thay vì học thuộc comment cũ.

File plan gốc, production Java, INSTRUCTION.md và lịch sử Git không bị sửa bởi bản chia học này. Người nào học phần nào có thể khác người từng viết một commit; phân công cuối phải được cả bốn người thống nhất.
