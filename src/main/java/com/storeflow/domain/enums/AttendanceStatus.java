package com.storeflow.domain.enums;

public enum AttendanceStatus {
    OPEN,    // Đã vào ca, chưa ra ca
    CLOSED,  // Đã ra ca, được tính giờ công
    VOID     // Đã hủy, giữ lịch sử và loại khỏi báo cáo
}
