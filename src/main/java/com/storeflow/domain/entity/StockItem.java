package com.storeflow.domain.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Objects;

/**
 * Đại diện cho một mặt hàng trong kho của cửa hàng.
 */
public class StockItem {
    /** Mã định danh duy nhất của mặt hàng (ví dụ: "SP001"), không thể thay đổi. */
    private final String id;

    /** Tên mặt hàng (ví dụ: "Cà phê sữa", "Nước suối"). */
    private String name;

    /** Đơn vị tính của mặt hàng (ví dụ: "chai", "hộp", "kg", "gói"). */
    private String unit;

    /** Số lượng tồn kho hiện tại. */
    private long quantity;

    /** Định mức tồn kho tối thiểu; nếu quantity < minThreshold sẽ bị cảnh báo thiếu hàng. */
    private long minThreshold;

    /** Số phiên bản của mặt hàng (tăng lên mỗi khi tồn kho thay đổi, dùng để kiểm tra xung đột khi kiểm đếm). */
    private long version;
    private boolean active = true;

    /** Thời điểm cập nhật thông tin mặt hàng gần nhất. */
    private Instant updatedAt;

    /** dóctring
     *
     * @param id mã mặt hàng (!= null)
     * @param name tên mặt hàng (!= null)
     * @param unit đơn vị tính (!= null)
     * @param quantity số lượng tồn kho ban đầu
     * @param minThreshold định mức tồn khô tối thiểu
     * @param updatedAt thời điểm khởi tạo (!= null)
     *
     */
    @JsonCreator
    public StockItem(@JsonProperty("id") String id,
                     @JsonProperty("name") String name,
                     @JsonProperty("unit") String unit,
                     @JsonProperty("quantity") long quantity,
                     @JsonProperty("minThreshold") long minThreshold,
                     @JsonProperty("updatedAt") Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.unit = Objects.requireNonNull(unit, "unit must not be null");
        this.quantity = quantity;
        this.minThreshold = minThreshold;
        this.version = 0L;
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }
    // getter & setter  đoọc thông tin và cập nhật thông tin mặt hàng
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public long getQuantity() { return quantity; }
    public void setQuantity(long quantity) { this.quantity = quantity; }
    public long getMinThreshold() { return minThreshold; }
    public void setMinThreshold(long minThreshold) { this.minThreshold = minThreshold; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }


    /** docstring
     * Tính tỷ lệ thiếu hụt so với định mức tối thiểu (dùng để xếp hạng ưu tiên trong IndexedMaxHeap).
     * Ví dụ: định mức 100, còn 20 -> thiếu 80 -> tỷ lệ = 0.8 (80%).
     *
     * @return tỷ lệ thiếu hụt từ 0.0 đến 1.0; trả về 0.0 nếu hàng đang đủ hoặc vượt định mức
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public double getShortageRatio() {
        if (minThreshold <= 0 || quantity >= minThreshold) {
            return 0.0;
        }
        return (double) (minThreshold - quantity) / minThreshold;
    }
}
