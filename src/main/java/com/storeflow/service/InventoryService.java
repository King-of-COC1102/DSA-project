package com.storeflow.service;

import com.storeflow.domain.entity.StockCountTask;
import com.storeflow.domain.entity.StockItem;
import com.storeflow.domain.entity.StockMovement;
import com.storeflow.domain.enums.CountStatus;
import com.storeflow.dsa.IndexedMaxHeap;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Xử lý toàn bộ nghiệp vụ quản lý kho hàng, nhập/xuất, kiểm đếm
 * và cảnh báo mặt hàng thiếu hụt ưu tiên cao nhất (SC2).
 */
@Service
public class InventoryService {

    /** Lưu trữ danh sách mặt hàng theo mã (itemId -> StockItem). */
    private final Map<String, StockItem> itemsById = new HashMap<>();

    /** Lưu lịch sử các lần nhập/xuất kho. */
    private final List<StockMovement> movements = new ArrayList<>();

    /** Lưu các phiếu kiểm đếm theo mã phiếu (taskId -> StockCountTask). */
    private final Map<String, StockCountTask> countTasksById = new HashMap<>();

    /**
     * Heap xếp hạng mặt hàng thiếu hụt:
     * Tỷ lệ thiếu hụt (shortageRatio) cao hơn -> ưu tiên cao hơn.
     * Nếu tỷ lệ bằng nhau -> so sánh theo ID (ID nhỏ hơn đứng trước).
     */
    private final IndexedMaxHeap<StockItem> shortageHeap = new IndexedMaxHeap<>(
            Comparator.comparingDouble(StockItem::getShortageRatio)
                    .thenComparing(StockItem::getId, Comparator.reverseOrder())
    );

    /**
     * Thêm một mặt hàng mới vào kho và cập nhật vào bảng cảnh báo nếu thiếu.
     */
    public synchronized StockItem addItem(String id, String name, String unit, long quantity, long minThreshold, Instant now) {
        if (itemsById.containsKey(id)) {
            throw new IllegalArgumentException("Mã mặt hàng đã tồn tại: " + id);
        }
        if (quantity < 0 || minThreshold < 0) {
            throw new IllegalArgumentException("Số lượng và định mức không được âm");
        }
        StockItem item = new StockItem(id, name, unit, quantity, minThreshold, now);
        itemsById.put(id, item);
        refreshShortageHeap(item);
        return item;
    }

    /**
     * Ghi nhận nhập kho (delta > 0) hoặc xuất kho (delta < 0).
     * Tự động tăng version của mặt hàng và cập nhật lại vị trí trong Heap.
     */
    public synchronized StockMovement recordMovement(String movementId, String itemId, long delta, String reason, String actorId, Instant now) {
        if (delta == 0) {
            throw new IllegalArgumentException("Số lượng thay đổi phải khác 0");
        }
        StockItem item = getItemOrThrow(itemId);
        long newQuantity = item.getQuantity() + delta;
        if (newQuantity < 0) {
            throw new IllegalStateException("Không đủ hàng trong kho để xuất: " + itemId);
        }

        item.setQuantity(newQuantity);
        item.setVersion(item.getVersion() + 1);
        item.setUpdatedAt(now);

        StockMovement movement = new StockMovement(movementId, itemId, delta, reason, actorId, now);
        movements.add(movement);

        refreshShortageHeap(item);
        return movement;
    }

    /**
     * Lấy mặt hàng đang thiếu hụt nghiêm trọng nhất (đứng đầu IndexedMaxHeap).
     * Trả về null nếu không có mặt hàng nào bị thiếu.
     */
    public synchronized StockItem getTopShortage() {
        return shortageHeap.peek();
    }

    /**
     * Tạo phiếu giao việc kiểm đếm tồn kho cho nhân viên.
     */
    public synchronized StockCountTask createCountTask(String taskId, String itemId, String employeeId, Instant now) {
        if (countTasksById.containsKey(taskId)) {
            throw new IllegalArgumentException("Mã phiếu kiểm đếm đã tồn tại: " + taskId);
        }
        StockItem item = getItemOrThrow(itemId);
        StockCountTask task = new StockCountTask(taskId, itemId, employeeId, item.getVersion(), now);
        countTasksById.put(taskId, task);
        return task;
    }

    /**
     * Nhân viên nộp kết quả số lượng thực tế đếm được.
     */
    public synchronized StockCountTask submitCountTask(String taskId, String employeeId, long countedQuantity, Instant now) {
        if (countedQuantity < 0) {
            throw new IllegalArgumentException("Số lượng kiểm đếm không được âm");
        }
        StockCountTask task = getTaskOrThrow(taskId);
        if (!Objects.equals(task.getAssignedToEmployeeId(), employeeId)) {
            throw new SecurityException("Nhân viên không được phân công phiếu này");
        }
        if (task.getStatus() != CountStatus.PENDING && task.getStatus() != CountStatus.ASSIGNED) {
            throw new IllegalStateException("Chỉ có thể nộp phiếu đang ở trạng thái PENDING");
        }

        task.setCountedQuantity(countedQuantity);
        task.setStatus(CountStatus.SUBMITTED);
        task.setUpdatedAt(now);
        return task;
    }

    /**
     * Chủ cửa hàng duyệt phiếu kiểm đếm và cập nhật lại số lượng tồn kho thực tế.
     * Sẽ báo lỗi nếu kho đã bị thay đổi (lệch version) trong lúc kiểm đếm.
     */
    public synchronized StockCountTask approveCountTask(String taskId, Instant now) {
        StockCountTask task = getTaskOrThrow(taskId);
        if (task.getStatus() != CountStatus.SUBMITTED || task.getCountedQuantity() == null) {
            throw new IllegalStateException("Phiếu chưa ở trạng thái SUBMITTED để duyệt");
        }

        StockItem item = getItemOrThrow(task.getItemId());
        if (item.getVersion() != task.getExpectedVersion()) {
            throw new IllegalStateException("Xung đột dữ liệu: mặt hàng đã thay đổi trong lúc kiểm đếm");
        }

        item.setQuantity(task.getCountedQuantity());
        item.setVersion(item.getVersion() + 1);
        item.setUpdatedAt(now);

        task.setStatus(CountStatus.APPROVED);
        task.setUpdatedAt(now);

        refreshShortageHeap(item);
        return task;
    }

    public synchronized StockItem findItemById(String itemId) {
        return itemsById.get(itemId);
    }

    public synchronized List<StockMovement> getMovements() {
        return new ArrayList<>(movements);
    }

    /**
     * Cập nhật mặt hàng vào Heap nếu đang thiếu (shortageRatio > 0),
     * hoặc xóa khỏi Heap nếu đã đủ hàng.
     */
    private void refreshShortageHeap(StockItem item) {
        if (item.isActive() && item.getShortageRatio() > 0) {
            shortageHeap.upsert(item.getId(), item);
        } else {
            shortageHeap.remove(item.getId());
        }
    }

    private StockItem getItemOrThrow(String itemId) {
        StockItem item = itemsById.get(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Không tìm thấy mặt hàng: " + itemId);
        }
        return item;
    }

    private StockCountTask getTaskOrThrow(String taskId) {
        StockCountTask task = countTasksById.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Không tìm thấy phiếu kiểm đếm: " + taskId);
        }
        return task;
    }

    public synchronized List<StockItem> getAllItems() {
        return new ArrayList<>(itemsById.values());
    }

    public synchronized List<StockCountTask> getAllCountTasks() {
        return new ArrayList<>(countTasksById.values());
    }

    public synchronized void restoreFromSnapshot(List<StockItem> items,
                                                 List<StockMovement> restoredMovements,
                                                 List<StockCountTask> tasks) {
        itemsById.clear();
        movements.clear();
        countTasksById.clear();
        while (!shortageHeap.isEmpty()) {
            shortageHeap.remove(shortageHeap.peek().getId());
        }

        if (items != null) {
            for (StockItem item : items) {
                itemsById.put(item.getId(), item);
                refreshShortageHeap(item);
            }
        }
        if (restoredMovements != null) {
            movements.addAll(restoredMovements);
        }
        if (tasks != null) {
            for (StockCountTask task : tasks) {
                countTasksById.put(task.getId(), task);
            }
        }
    }

}