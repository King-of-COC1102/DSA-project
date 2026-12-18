package com.storeflow.domain;

import java.time.Instant;

public record AttendanceKey(Instant checkIn, String attendanceId) implements Comparable<AttendanceKey> {
    @Override
    public int compareTo(AttendanceKey other) {
        int byTime = checkIn.compareTo(other.checkIn);
        return byTime != 0 ? byTime : attendanceId.compareTo(other.attendanceId);
    }
}
