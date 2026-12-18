package com.storeflow.domain.entity;
import com.storeflow.domain.enums.AttendanceStatus;

import java.time.Instant;

public class AttendanceRecord {
    /** Mã dùng để tra cứu một bản ghi chấm công cụ thể. */
    private final String id;
    /** Mã nhân viên được chấm công. */
    private final String employeeId;
    /** Mã ca làm việc mà bản ghi chấm công thuộc về. */
    private final String shiftId;
    /** Lý do được ghi kèm bản chấm công. */
    private String reason;
    /** Thời điểm nhân viên chấm công vào ca. */
    private Instant in;
    /** Thời điểm nhân viên chấm công ra ca. */
    private Instant out;
    /** Trạng thái bản chấm công, gồm đang mở (OPEN), đã đóng (CLOSED) hoặc đã hủy (VOID). */
    private AttendanceStatus status;

    /** Tạo bản chấm công cho một nhân viên trong một ca với giờ vào, giờ ra, lý do và trạng thái được cung cấp. */
    public AttendanceRecord(String id,
                            String employeeId,
                            String shiftId,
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

    /** Trả về mã của bản chấm công. */
    public String getId() {
        return id;
    }

    /** Trả về mã nhân viên để xác định bản chấm công thuộc về ai. */
    public String getEmployeeId() {
        return employeeId;
    }


    /** Trả về mã ca làm việc tương ứng với bản chấm công. */
    public String getShiftId() {
        return shiftId;
    }

    /** Trả về lý do đã ghi kèm bản chấm công. */
    public String getReason() {
        return reason;
    }

    /** Cập nhật lý do ghi kèm bản chấm công. */
    public void setReason(String reason) {
        this.reason = reason;
    }

    /** Trả về thời điểm nhân viên vào ca. */
    public Instant getIn() {
        return in;
    }

    /** Ghi nhận thời điểm nhân viên vào ca. */
    public void setIn(Instant in) {
        this.in = in;
    }

    /** Trả về thời điểm nhân viên ra ca. */
    public Instant getOut() {
        return out;
    }

    /** Ghi nhận thời điểm nhân viên ra ca. */
    public void setOut(Instant out) {
        this.out = out;
    }

    /** Cho biết bản chấm công đang mở, đã đóng hay đã hủy. */
    public AttendanceStatus getStatus() {
        return status;
    }

    /** Cập nhật trạng thái của bản chấm công. */
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
