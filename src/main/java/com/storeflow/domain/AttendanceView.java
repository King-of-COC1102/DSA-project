package com.storeflow.domain;

import com.storeflow.domain.enums.AttendanceStatus;
import java.time.Instant;

public record AttendanceView(String id, String employeeId, String shiftId, Instant in, Instant out, AttendanceStatus status) {}
