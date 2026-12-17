package com.storeflow.service;

import com.storeflow.persistence.StoreSnapshot;
import com.storeflow.repository.SnapshotRepository;

import java.io.IOException;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Điều phối quá trình chụp dữ liệu nhất quán trên RAM để lưu xuống ổ cứng
 * và khôi phục lại toàn bộ dữ liệu cùng các chỉ mục khi hệ thống khởi động lại.
 */
public class SnapshotService {

    private final SnapshotRepository snapshotRepository;
    private final InventoryService inventoryService;

    public SnapshotService(SnapshotRepository snapshotRepository, InventoryService inventoryService) {
        this.snapshotRepository = Objects.requireNonNull(snapshotRepository, "snapshotRepository must not be null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
    }

    /**
     * Thu thập toàn bộ dữ liệu gốc hiện tại trên RAM và lưu xuống file thông qua {@link SnapshotRepository}.
     *
     * @param now thời điểm thực hiện lưu
     * @return bản chụp {@link StoreSnapshot} vừa được lưu
     * @throws IOException nếu quá trình ghi file gặp sự cố
     */
    public StoreSnapshot saveSnapshot(Instant now) throws IOException {
        StoreSnapshot snapshot = new StoreSnapshot(
                now,
                inventoryService.getAllItems(),
                inventoryService.getMovements(),
                inventoryService.getAllCountTasks()
        );
        snapshotRepository.save(snapshot);
        return snapshot;
    }

    /**
     * Đọc bản chụp từ ổ cứng (nếu có) và khôi phục lại toàn bộ dữ liệu
     * cùng các cấu trúc chỉ mục (như {@code IndexedMaxHeap}) trên RAM.
     *
     * @return {@code true} nếu có dữ liệu cũ và đã khôi phục thành công,
     *         {@code false} nếu chưa có file dữ liệu nào trước đó
     * @throws IOException nếu file dữ liệu bị hỏng hoặc không đọc được
     */
    public boolean restoreSnapshot() throws IOException {
        Optional<StoreSnapshot> loaded = snapshotRepository.load();
        if (loaded.isEmpty()) {
            return false;
        }
        StoreSnapshot snapshot = loaded.get();
        inventoryService.restoreFromSnapshot(
                snapshot.getStockItems(),
                snapshot.getStockMovements(),
                snapshot.getStockCountTasks()
        );
        // TODO: Sau này khi ghép với TV1, TV2, TV3, gọi thêm hàm restore của các module đó tại đây.
        return true;
    }
}