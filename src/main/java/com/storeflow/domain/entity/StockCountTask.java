package com.storeflow.domain.entity;

import com.storeflow.domain.enums.CountStatus;
import java.time.Instant;
import java.util.Objects;

/**
 * Phiếu giao việc kiểm đếm tồn kho thực tế cho nhân viên.
 *
 * @author Tuan Anh
 */
public class StockCountTask {
    /** Mã định danh duy nhất của phiếu kiểm đếm (ví dụ: "CNT001"). */
    private final String id;
    private final String shiftId;

    /** Mã của mặt hàng cần kiểm đếm (liên kết với {@link StockItem#getId()}). */
    private final String itemId;

    /** Mã nhân viên được giao nhiệm vụ đi kiểm đếm mặt hàng này. */
    private final String assignedToEmployeeId;

    /** Phiên bản (version) của mặt hàng tại thời điểm tạo phiếu; dùng để phát hiện nếu kho bị thay đổi trong lúc đang kiểm đếm. */
    private final long expectedVersion;

    /** Số lượng thực tế nhân viên đếm được (ban đầu là null cho đến khi nhân viên nộp kết quả). */
    private Long countedQuantity;

    /** Trạng thái hiện tại của phiếu kiểm đếm (PENDING, SUBMITTED, APPROVED, REJECTED). */
    private CountStatus status;

    /** Thời điểm tạo phiếu giao việc. */
    private final Instant createdAt;

    /** Thời điểm cập nhật trạng thái phiếu gần nhất. */
    private Instant updatedAt;

    /**
     * Khởi tạo một phiếu kiểm đếm mới với trạng thái mặc định là {@link CountStatus#PENDING}.
     *
     * @param id                   mã phiếu kiểm đếm (không được null)
     * @param itemId               mã mặt hàng cần kiểm đếm (không được null)
     * @param assignedToEmployeeId mã nhân viên được giao việc (không được null)
     * @param expectedVersion      phiên bản mặt hàng lúc giao việc
     * @param createdAt            thời điểm tạo phiếu (không được null)
     */
    public StockCountTask(String id, String itemId, String assignedToEmployeeId, long expectedVersion, Instant createdAt) {
        this(id, null, itemId, assignedToEmployeeId, expectedVersion, createdAt);
    }

    public StockCountTask(String id, String shiftId, String itemId, String assignedToEmployeeId,
                          long expectedVersion, Instant createdAt) {
        this.shiftId = shiftId;
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.itemId = Objects.requireNonNull(itemId, "itemId must not be null");
        this.assignedToEmployeeId = Objects.requireNonNull(assignedToEmployeeId, "assignedToEmployeeId must not be null");
        this.expectedVersion = expectedVersion;
        this.status = shiftId == null ? CountStatus.PENDING : CountStatus.ASSIGNED;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = createdAt;
    }

    // Các hàm Getter / Setter để đọc và cập nhật thông tin phiếu kiểm đếm
    public String getShiftId() { return shiftId; }
    public String getId() { return id; }
    public String getItemId() { return itemId; }
    public String getAssignedToEmployeeId() { return assignedToEmployeeId; }
    public long getExpectedVersion() { return expectedVersion; }
    public Long getCountedQuantity() { return countedQuantity; }
    public void setCountedQuantity(Long countedQuantity) { this.countedQuantity = countedQuantity; }
    public CountStatus getStatus() { return status; }
    public void setStatus(CountStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}