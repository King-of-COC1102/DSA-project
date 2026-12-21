package com.storeflow.service;

import com.storeflow.persistence.JsonSnapshotRepository;
import com.storeflow.persistence.StoreSnapshot;
import com.storeflow.repository.SnapshotRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Điều phối quá trình chụp dữ liệu nhất quán trên RAM để lưu xuống ổ cứng
 * và khôi phục lại toàn bộ dữ liệu cùng các chỉ mục khi hệ thống khởi động lại.
 */
@Service
public class SnapshotService {

    private final SnapshotRepository snapshotRepository;
    private final InventoryService inventoryService;

    /**
     * Constructor dùng cho Spring Boot: tự động trỏ tới file data/store.json.
     */
    @Autowired
    public SnapshotService(InventoryService inventoryService) {
        this.snapshotRepository = new JsonSnapshotRepository(Paths.get("data/store.json"));
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
    }

    /**
     * Constructor dùng cho Unit Test (truyền repository giả lập).
     */
    public SnapshotService(SnapshotRepository snapshotRepository, InventoryService inventoryService) {
        this.snapshotRepository = Objects.requireNonNull(snapshotRepository, "snapshotRepository must not be null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
    }

    /**
     * Tự động chạy khi vừa bật StoreFlowApplication để khôi phục dữ liệu từ data/store.json.
     */
    @PostConstruct
    public void init() {
        try {
            restoreSnapshot();
        } catch (IOException e) {
            System.err.println("Không thể khôi phục dữ liệu: " + e.getMessage());
        }
    }

    /**
     * Thu thập toàn bộ dữ liệu gốc hiện tại trên RAM và lưu xuống file thông qua {@link SnapshotRepository}.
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