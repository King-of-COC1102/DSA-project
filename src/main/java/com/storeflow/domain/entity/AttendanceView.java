package com.storeflow.domain.entity;

import java.time.Instant;

public class AttendanceView {
    private int id;
    private final int employeeId;
    private final int shiftId;
    private Instant in;
    private Instant out;
    private AttendanceStatus status;

    public AttendanceView(int employeeId, int shiftId, int id, Instant in, Instant out, AttendanceStatus status) {
        this.employeeId = employeeId;
        this.shiftId = shiftId;
        this.id = id;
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
