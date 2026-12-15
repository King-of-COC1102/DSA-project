package com.storeflow.domain.entity;

import com.storeflow.domain.enums.Role;

public class Account {
    private String username;
    private String passwordHash;
    private final int employeeId;
    private Role role;
    private boolean active;

    public Account(String username, String passwordHash, int employeeId, Role role, boolean active) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.employeeId = employeeId;
        this.role = role;
        this.active = active;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }


}
