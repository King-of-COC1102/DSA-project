package com.storeflow.domain.entity;

import com.storeflow.domain.enums.Role;

public class Account {
    /** Tên dùng để đăng nhập vào tài khoản. */
    private String username;
    /** Giá trị băm của mật khẩu, dùng để đối chiếu khi đăng nhập. */
    private String passwordHash;
    /** Mã liên kết tài khoản với hồ sơ nhân viên. */
    private final String employeeId;
    /** Vai trò dùng để xác định quyền của tài khoản. */
    private Role role;
    /** Cho biết tài khoản đang được kích hoạt hay đã bị vô hiệu hóa. */
    private boolean active;

    /** Tạo tài khoản với thông tin đăng nhập, mã nhân viên, vai trò và trạng thái ban đầu. */
    public Account(String username,
                   String passwordHash,
                   String employeeId,
                   Role role,
                   boolean active) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.employeeId = employeeId;
        this.role = role;
        this.active = active;
    }

    /** Trả về giá trị băm đã lưu để kiểm tra mật khẩu. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Lưu giá trị mật khẩu đã được băm từ trước. */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Trả về tên đăng nhập của tài khoản. */
    public String getUsername() {
        return username;
    }

    /** Đổi tên đăng nhập của tài khoản. */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Trả về mã nhân viên để tra cứu hồ sơ liên kết với tài khoản. */
    public String getEmployeeId() {
        return employeeId;
    }

    /** Trả về vai trò hiện tại của tài khoản. */
    public Role getRole() {
        return role;
    }

    /** Gán vai trò mới cho tài khoản. */
    public void setRole(Role role) {
        this.role = role;
    }

    /** Kiểm tra tài khoản có đang được kích hoạt hay không. */
    public boolean isActive() {
        return active;
    }

    /** Đặt trạng thái tài khoản thành kích hoạt hoặc vô hiệu hóa. */
    public void setActive(boolean active) {
        this.active = active;
    }


}
