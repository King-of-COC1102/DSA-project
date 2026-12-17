package com.storeflow.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.storeflow.repository.SnapshotRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Optional;

/**
 * Thực thi {@link SnapshotRepository} bằng cách đọc/ghi file JSON thông qua Jackson.
 * Sử dụng cơ chế ghi ra file tạm rồi thay thế file đích để đảm bảo an toàn dữ liệu.
 */
public class JsonSnapshotRepository implements SnapshotRepository {

    private final Path filePath;
    private final ObjectMapper objectMapper;

    /**
     * Khởi tạo repository với đường dẫn file JSON đích (ví dụ: {@code data/store.json}).
     *
     * @param filePath đường dẫn tới file JSON lưu trữ
     */
    public JsonSnapshotRepository(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "filePath must not be null");
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Ghi dữ liệu ra file tạm cùng thư mục, sau đó di chuyển đè lên file đích
     * để tránh làm hỏng file chính nếu quá trình ghi bị gián đoạn.
     */
    @Override
    public void save(StoreSnapshot snapshot) throws IOException {
        Objects.requireNonNull(snapshot, "snapshot must not be null");
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tempFile = Files.createTempFile(parent, "store-", ".tmp");
        try {
            objectMapper.writeValue(tempFile.toFile(), snapshot);
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.deleteIfExists(tempFile);
            throw e;
        }
    }

    /**
     * Đọc dữ liệu từ file JSON lên {@link StoreSnapshot}.
     * Trả về {@link Optional#empty()} nếu file chưa tồn tại hoặc đang rỗng.
     */
    @Override
    public Optional<StoreSnapshot> load() throws IOException {
        if (Files.notExists(filePath) || Files.size(filePath) == 0) {
            return Optional.empty();
        }
        StoreSnapshot snapshot = objectMapper.readValue(filePath.toFile(), StoreSnapshot.class);
        return Optional.ofNullable(snapshot);
    }
}