package com.storeflow.domain.entity;

import java.time.Instant;
import java.util.Objects;

/**
 * Ghi nhận một lần biến động kho (nhập kho hoặc xuất kho).
 */
public class StockMovement {
    /** Mã định danh duy nhất của giao dịch nhập/xuất . */
    private final String id;

    /** Mã của mặt hàng bị thay đổi số lượng (liên kết với {@link StockItem#getId()}). */
    private final String itemId;

    /** Số lượng thay đổi: số dương (+) là nhập kho, số âm (-) là xuất kho. */
    private final long delta;

    /** Lý do nhập hoặc xuất kho (ví dụ: "Nhập hàng mới", "Xuất bán", "Hàng hỏng"). */
    private final String reason;

    /** Mã của người thực hiện thao tác nhập/xuất (chủ cửa hàng hoặc nhân viên). */
    private final String actorId;

    /** Thời điểm thực hiện giao dịch. */
    private final Instant createdAt;

    /**
     * Khởi tạo một bản ghi biến động kho mới.
     *
     * @param id        mã giao dịch (không được null)
     * @param itemId    mã mặt hàng (không được null)
     * @param delta     số lượng thay đổi (+ nếu nhập, - nếu xuất)
     * @param reason    lý do nhập/xuất
     * @param actorId   mã người thực hiện (không được null)
     * @param createdAt thời điểm giao dịch (không được null)
     */
    public StockMovement(String id, String itemId, long delta, String reason, String actorId, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.itemId = Objects.requireNonNull(itemId, "itemId must not be null");
        this.delta = delta;
        this.reason = reason;
        this.actorId = Objects.requireNonNull(actorId, "actorId must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    // --- Các hàm Getter để đọc thông tin giao dịch ---
    public String getId() { return id; }
    public String getItemId() { return itemId; }
    public long getDelta() { return delta; }
    public String getReason() { return reason; }
    public String getActorId() { return actorId; }
    public Instant getCreatedAt() { return createdAt; }
}