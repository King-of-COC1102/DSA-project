package com.storeflow.domain.enums;

/**
 * Trạng thái của một phiếu giao việc kiểm đếm hàng tồn kho.
 */
public enum CountStatus {
    /** Mới tạo, đang chờ nhân viên kiểm đếm. */
    PENDING,
    ASSIGNED,
    /** Nhân viên đã kiểm đếm xong, chờ chủ cửa hàng duyệt. */
    SUBMITTED,
    /** Chủ cửa hàng đã duyệt kết quả kiểm đếm. */
    APPROVED,
    /** Phiếu kiểm đếm bị từ chối hoặc hủy bỏ. */
    REJECTED
}