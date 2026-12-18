package com.storeflow.domain.entity;

import com.storeflow.domain.enums.Role;

public record Actor(String accountId, String employeeId, Role role) {

    public boolean isOwner() {
        return role == Role.OWNER;
    }

    public boolean isEmployee() {
        return role == Role.EMPLOYEE;
    }
}
