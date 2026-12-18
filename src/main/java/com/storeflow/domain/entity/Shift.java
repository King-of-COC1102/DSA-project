package com.storeflow.domain.entity;

import java.time.LocalDate;
import java.util.List;

public class Shift {
    /** Mã định danh của ca làm việc. */
    private final String id;
    /** Ngày diễn ra ca làm việc. */
    private final LocalDate date;
    /** Số hiệu khung giờ của ca trong ngày. */
    private final int slot;
    /** Số lượt đăng ký tối đa có thể được xác nhận cho ca này. */
    private final int capacity;
    /** Danh sách mã của các lượt đăng ký đã được xác nhận. */
    private List<String> confirmedIds;

    /** Tạo ca làm việc và kiểm tra danh sách đăng ký đã xác nhận ban đầu. */
    public Shift(String id, LocalDate date, int slot, int capacity, List<String> confirmedIds)
    {
        this.id = id;
        this.date = date;
        this.slot = slot;
        this.capacity = capacity;
        setConfirmedIds(confirmedIds);
    }

    /** Trả về mã dùng để tra cứu ca làm việc. */
    public String getId() { return id; }
    /** Trả về ngày diễn ra ca. */
    public LocalDate getDate() { return date; }
    /** Cho biết ca thuộc khung giờ nào trong ngày. */
    public int getSlot() { return slot; }
    /** Trả về số chỗ tối đa của ca. */
    public int getCapacity() { return capacity; }
    /** Trả về danh sách chỉ đọc chứa mã các lượt đăng ký đã được xác nhận. */
    public List<String> getConfirmedIds() { return confirmedIds; }

    /** Thay toàn bộ danh sách đã xác nhận. Các mã đăng ký phải khác nhau và tổng số mã không được vượt quá số chỗ của ca. */
    public final void setConfirmedIds(List<String> confirmedIds) {
        List<String> ids = List.copyOf(confirmedIds);
        if (ids.size() > capacity || ids.stream().distinct().count() != ids.size()) {
            throw new IllegalArgumentException("Invalid confirmed registrations");
        }
        this.confirmedIds = ids;
    }
}
