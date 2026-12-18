package com.storeflow.domain.entity;

public class Employee {
    /** Mã dùng để phân biệt nhân viên và liên kết với các bản ghi khác. */
    private final String id;
    /** Tên nhân viên trong hồ sơ. */
    private String name;
    /** Cho biết hồ sơ nhân viên có đang hoạt động hay không. */
    private boolean active;

    /** Tạo hồ sơ nhân viên với mã, tên và trạng thái hoạt động ban đầu. */
    public Employee(String id, String name, boolean active) {
        this.id = id;
        this.name = name;
        this.active = active;
    }

    /** Trả về tên nhân viên để hiển thị trên hồ sơ. */
    public String getName() {
        return name;
    }

    /** Cập nhật tên nhân viên trong hồ sơ. */
    public void setName(String name) {
        this.name = name;
    }

    /** Trả về mã dùng để tra cứu nhân viên. */
    public String getId() {
        return id;
    }

    /** Kiểm tra hồ sơ nhân viên có đang hoạt động hay không. */
    public boolean isActive() {
        return active;
    }

    /** Đánh dấu hồ sơ nhân viên là đang hoạt động hoặc ngừng hoạt động. */
    public void setActive(boolean active) {
        this.active = active;
    }

}
