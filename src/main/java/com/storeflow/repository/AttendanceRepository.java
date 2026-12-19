package com.storeflow.repository;

import com.storeflow.domain.entity.AttendanceRecord;

import java.time.Instant;
import java.util.List;

public interface AttendanceRepository {

    // Thêm bản ghi mới. Khi nhân viên IN
    void insert(AttendanceRecord record);

    // MC1: tìm theo mã, không có thì trả null
    AttendanceRecord findById(String id);

   // Bản ghi OPEN hiện tại của nhân viên; không có thì null
    AttendanceRecord findOpenByEmployee(String employeeId);

    // Nhân viên này đã có bản ghi (kể cả VOID) cho ca này chưa
    boolean existsForShift(String employeeId, String shiftId);

    //OUT: đóng bản ghi
    void close(AttendanceRecord record, Instant out);

    // Chủ sửa giờ, nếu IN đổi thì cập nhật chỉ mục thời gian
    void changeTimes(AttendanceRecord record, Instant newIn, Instant newOut, String reason);

    // Chủ hủy: đổi trạng thái VOID, không xóa
    void voidRecord(AttendanceRecord record, String reason);

    //MC2: Lịch sử theo khoảng thời gian (MC2)
    //Nhận hai mốc thời gian, trả về danh sách bản ghi có giờ IN trong [from, toExclusive)
    List<AttendanceRecord> range(Instant from, Instant toExclusive);

}