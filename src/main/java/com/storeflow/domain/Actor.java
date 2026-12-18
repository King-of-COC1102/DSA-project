package com.storeflow.domain;

import com.storeflow.domain.enums.Role;

public class Actor {
    /** Mã tài khoản đang thực hiện thao tác. */
    private final String accountId;
    /** Mã hồ sơ nhân viên gắn với tài khoản này. */
    private final String employeeId;
    /** Vai trò của người đang thực hiện thao tác. */
    private Role role;

    /** Tạo đối tượng đại diện cho người thực hiện thao tác từ mã tài khoản, mã nhân viên và vai trò. */
    public Actor(String accountId, String employeeId, Role role) {
        this.accountId = accountId;
        this.employeeId = employeeId;
        this.role = role;
    }

    /** Trả về mã tài khoản thực hiện thao tác. */
    public String getAccountId() {
        return accountId;
    }

    /** Trả về mã nhân viên tương ứng với người thực hiện thao tác. */
    public String getEmployeeId() {
        return employeeId;
    }

    /** Cho biết người thực hiện thao tác đang có vai trò nào. */
    public Role getRole() {
        return role;
    }

    /** Cập nhật vai trò của người thực hiện thao tác. */
    public void setRole(Role role) {
        this.role = role;
    }

    /** Kiểm tra người thực hiện thao tác có vai trò chủ cửa hàng hay không. */
    public boolean isOwner() {
        return role == Role.OWNER;
    }

    /** Kiểm tra người thực hiện thao tác có vai trò nhân viên hay không. */
    public boolean isEmployee() {
        return role == Role.EMPLOYEE;
    }
}

