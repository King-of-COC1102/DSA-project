package com.storeflow.security;
import com.storeflow.domain.enums.Role;

public record StorePrincipal(String username, String employeeId, Role role) {
}