package com.storeflow.controller;

import com.storeflow.domain.entity.StockCountTask;
import com.storeflow.domain.entity.StockItem;
import com.storeflow.domain.entity.StockMovement;
import com.storeflow.service.InventoryService;
import com.storeflow.service.SnapshotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

/**
 * REST Controller tiếp nhận các yêu cầu HTTP liên quan đến quản lý kho hàng,
 * nhập/xuất, kiểm đếm, cảnh báo hàng thiếu (SC2) và lưu trữ JSON.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final SnapshotService snapshotService;

    public InventoryController(InventoryService inventoryService, SnapshotService snapshotService) {
        this.inventoryService = inventoryService;
        this.snapshotService = snapshotService;
    }

    /**
     * Thêm một mặt hàng mới vào kho.
     */
    @PostMapping("/items")
    public ResponseEntity<StockItem> addItem(@RequestBody Map<String, Object> body) {
        StockItem item = inventoryService.addItem(
                (String) body.get("id"),
                (String) body.get("name"),
                (String) body.get("unit"),
                ((Number) body.get("quantity")).longValue(),
                ((Number) body.get("minThreshold")).longValue(),
                Instant.now()
        );
        return ResponseEntity.ok(item);
    }

    /**
     * Ghi nhận nhập kho (delta > 0) hoặc xuất kho (delta < 0).
     */
    @PostMapping("/movements")
    public ResponseEntity<StockMovement> recordMovement(@RequestBody Map<String, Object> body) {
        StockMovement movement = inventoryService.recordMovement(
                (String) body.get("movementId"),
                (String) body.get("itemId"),
                ((Number) body.get("delta")).longValue(),
                (String) body.get("reason"),
                (String) body.get("actorId"),
                Instant.now()
        );
        return ResponseEntity.ok(movement);
    }

    /**
     * Lấy mặt hàng đang thiếu hụt nghiêm trọng nhất (SC2 - Indexed Max Heap).
     */
    @GetMapping("/shortages/top")
    public ResponseEntity<StockItem> getTopShortage() {
        StockItem top = inventoryService.getTopShortage();
        if (top == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(top);
    }

    /**
     * Tạo phiếu giao việc kiểm đếm tồn kho cho nhân viên.
     */
    @PostMapping("/counts")
    public ResponseEntity<StockCountTask> createCountTask(@RequestBody Map<String, Object> body) {
        StockCountTask task = inventoryService.createCountTask(
                (String) body.get("taskId"),
                (String) body.get("itemId"),
                (String) body.get("employeeId"),
                Instant.now()
        );
        return ResponseEntity.ok(task);
    }

    /**
     * Nhân viên nộp kết quả số lượng thực tế đếm được.
     */
    @PostMapping("/counts/{taskId}/submit")
    public ResponseEntity<StockCountTask> submitCountTask(@PathVariable String taskId,
                                                          @RequestBody Map<String, Object> body) {
        StockCountTask task = inventoryService.submitCountTask(
                taskId,
                (String) body.get("employeeId"),
                ((Number) body.get("countedQuantity")).longValue(),
                Instant.now()
        );
        return ResponseEntity.ok(task);
    }

    /**
     * Chủ cửa hàng duyệt phiếu kiểm đếm và cập nhật lại tồn kho.
     */
    @PostMapping("/counts/{taskId}/approve")
    public ResponseEntity<StockCountTask> approveCountTask(@PathVariable String taskId) {
        StockCountTask task = inventoryService.approveCountTask(taskId, Instant.now());
        return ResponseEntity.ok(task);
    }

    /**
     * Lưu toàn bộ dữ liệu hiện tại xuống file data/store.json.
     */
    @PostMapping("/save")
    public ResponseEntity<String> saveToDisk() throws IOException {
        snapshotService.saveSnapshot(Instant.now());
        return ResponseEntity.ok("Đã lưu dữ liệu xuống data/store.json thành công!");
    }
}