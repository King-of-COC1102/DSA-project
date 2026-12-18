package com.storeflow.domain.entity;

import com.storeflow.domain.enums.RegistrationStatus;

public class ShiftRegistration {
    private final String id;
    private final String employeeId;
    private final String shiftId;
    private final long sequence;
    private RegistrationStatus status;

    public ShiftRegistration(String id, String employeeId, String shiftId, long sequence, RegistrationStatus status) {
        this.id = id;
        this.employeeId = employeeId;
        this.shiftId = shiftId;
        this.sequence = sequence;
        this.status = status;
    }

    public String getId() { return id; }
    public String getEmployeeId() { return employeeId; }
    public String getShiftId() { return shiftId; }
    public long getSequence() { return sequence; }
    public RegistrationStatus getStatus() { return status; }

    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }
}
