package com.storeflow.repository;

import com.storeflow.persistence.StoreSnapshot;
import java.io.IOException;
import java.util.Optional;

/**
 * Giao diện (Interface) quy định các thao tác lưu và đọc bản chụp dữ liệu (snapshot)
 * của toàn bộ cửa hàng, tách biệt khỏi chi tiết kỹ thuật lưu trữ (JSON, file, v.v.).
 */
public interface SnapshotRepository {

    /**
     * Lưu bản chụp dữ liệu hiện tại xuống nơi lưu trữ bền vững.
     *
     * @param snapshot đối tượng chứa toàn bộ dữ liệu gốc cần lưu
     * @throws IOException nếu xảy ra lỗi trong quá trình ghi dữ liệu
     */
    void save(StoreSnapshot snapshot) throws IOException;

    /**
     * Đọc bản chụp dữ liệu đã lưu trước đó lên để phục vụ khôi phục hệ thống.
     *
     * @return {@link Optional} chứa {@link StoreSnapshot} nếu file tồn tại,
     *         hoặc {@link Optional#empty()} nếu chưa có dữ liệu lưu trữ
     * @throws IOException nếu xảy ra lỗi đọc hoặc dữ liệu bị hỏng
     */
    Optional<StoreSnapshot> load() throws IOException;
}