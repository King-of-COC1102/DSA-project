package com.storeflow.domain.entity;

import com.storeflow.domain.enums.RegistrationStatus;

public class ShiftRegistration {
    /** Mã định danh của lượt đăng ký ca. */
    private final String id;
    /** Mã nhân viên thực hiện đăng ký. */
    private final String employeeId;
    /** Mã ca làm việc mà nhân viên đăng ký. */
    private final String shiftId;
    /** Số thứ tự dùng để xác định lượt đăng ký nào đến trước. */
    private final long sequence;
    /** Trạng thái của lượt đăng ký, chẳng hạn đang chờ hoặc đã được xác nhận. */
    private RegistrationStatus status;

    /** Tạo lượt đăng ký của một nhân viên cho một ca, với số thứ tự và trạng thái ban đầu. */
    public ShiftRegistration(String id,
                             String employeeId,
                             String shiftId,
                             long sequence,
                             RegistrationStatus status) {
        this.id = id;
        this.employeeId = employeeId;
        this.shiftId = shiftId;
        this.sequence = sequence;
        this.status = status;
    }

    /** Trả về mã dùng để tra cứu lượt đăng ký. */
    public String getId() { return id; }
    /** Trả về mã của nhân viên đã đăng ký. */
    public String getEmployeeId() { return employeeId; }
    /** Trả về mã của ca làm việc được đăng ký. */
    public String getShiftId() { return shiftId; }
    /** Trả về số thứ tự để so sánh thứ tự các lượt đăng ký. */
    public long getSequence() { return sequence; }
    /** Cho biết lượt đăng ký đang chờ, đã xác nhận, đã hủy hay bị từ chối. */
    public RegistrationStatus getStatus() { return status; }

    /** Cập nhật trạng thái của lượt đăng ký. */
    public void setStatus(RegistrationStatus status) {
        this.status = status;
    }
}
