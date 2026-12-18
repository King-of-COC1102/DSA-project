package com.storeflow.domain;

import com.storeflow.domain.enums.Role;

public class Actor {
    private final int accountId;
    private final String employeeId;
    private Role role;

    public Actor(int accountId, String employeeId, Role role) {
        this.accountId = accountId;
        this.employeeId = employeeId;
        this.role = role;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isOwner() {
        return role == Role.OWNER;
    }

    public boolean isEmployee() {
        return role == Role.EMPLOYEE;
    }
}

