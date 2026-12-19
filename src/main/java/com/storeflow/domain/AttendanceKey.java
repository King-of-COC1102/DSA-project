package com.storeflow.domain;

import java.time.Instant;

public class AttendanceKey implements Comparable<AttendanceKey> {
    private final Instant checkIn; //Thời gian IN
    private final String attendanceId; //Mã

    //Constructor
    public AttendanceKey(Instant checkIn, String attendanceId) {
        this.checkIn = checkIn;
        this.attendanceId = attendanceId;
    }

    //Getter
    public Instant getCheckIn() { return checkIn; }
    public String getAttendanceId() { return attendanceId; }

    @Override
    public int compareTo(AttendanceKey other) {
        // So giờ IN
        int soGio = this.checkIn.compareTo(other.checkIn); //Hàm mặc định của Java, nếu kí tự thì tự chuyển về ASCII
        if (soGio != 0) {
            return soGio;
        }
        // Giờ bằng nhau thì so mã
        return this.attendanceId.compareTo(other.attendanceId);
    }
}
