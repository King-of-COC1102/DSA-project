package com.storeflow.domain.entity;
import com.storeflow.domain.enums.AttendanceStatus;

import java.time.Instant;

public class AttendanceRecord {
    private final int id;
    private final int employeeId;
    private final int shiftId;
    private String reason;
    private Instant in;
    private Instant out;
    private AttendanceStatus status;

    public AttendanceRecord(int id,
                            int employeeId,
                            int shiftId,
                            String reason,
                            Instant in,
                            Instant out,
                            AttendanceStatus status) {
        this.id = id;
        this.employeeId = employeeId;
        this.shiftId = shiftId;
        this.reason = reason;
        this.in = in;
        this.out = out;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getEmployeeId() {
        return employeeId;
    }


    public int getShiftId() {
        return shiftId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getIn() {
        return in;
    }

    public void setIn(Instant in) {
        this.in = in;
    }

    public Instant getOut() {
        return out;
    }

    public void setOut(Instant out) {
        this.out = out;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
