package com.storeflow.persistence;

import com.storeflow.domain.entity.Account;
import com.storeflow.domain.entity.StockCountTask;
import com.storeflow.domain.entity.StockItem;
import com.storeflow.domain.entity.StockMovement;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Bản chụp (snapshot) chứa toàn bộ dữ liệu nghiệp vụ gốc của cửa hàng tại một thời điểm,
 * dùng để serialize sang JSON và khôi phục lại các chỉ mục khi khởi động lại.
 */
public class StoreSnapshot {


    /** Thời điểm tạo bản chụp dữ liệu. */
    private Instant savedAt;

    /** Danh sách các mặt hàng trong kho (TV4). */
    private List<StockItem> stockItems = new ArrayList<>();

    /** Lịch sử các lần nhập/xuất kho (TV4). */
    private List<StockMovement> stockMovements = new ArrayList<>();

    /** Danh sách các phiếu kiểm đếm kho (TV4). */
    private List<StockCountTask> stockCountTasks = new ArrayList<>();

    private List<Account> accounts = new ArrayList<>();
    // TODO: Sau khi TV1, TV2, TV3 chốt xong entity, bổ sung thêm danh sách
    // employees, attendanceRecords, shifts, shiftRegistrations vào đây.

    /** Constructor mặc định bắt buộc phải có để Jackson đọc file JSON. */
    public StoreSnapshot() {
    }

    public StoreSnapshot(Instant savedAt,
                         List<StockItem> stockItems,
                         List<StockMovement> stockMovements,
                         List<StockCountTask> stockCountTasks,
                         List<Account> accounts
    ) {
        this.savedAt = savedAt;
        if (stockItems != null) this.stockItems = stockItems;
        if (stockMovements != null) this.stockMovements = stockMovements;
        if (stockCountTasks != null) this.stockCountTasks = stockCountTasks;
        setAccounts(accounts);
    }

    public Instant getSavedAt() { return savedAt; }
    public void setSavedAt(Instant savedAt) { this.savedAt = savedAt; }

    public List<StockItem> getStockItems() { return stockItems; }
    public void setStockItems(List<StockItem> stockItems) { this.stockItems = stockItems; }

    public List<StockMovement> getStockMovements() { return stockMovements; }
    public void setStockMovements(List<StockMovement> stockMovements) { this.stockMovements = stockMovements; }

    public List<StockCountTask> getStockCountTasks() { return stockCountTasks; }
    public void setStockCountTasks(List<StockCountTask> stockCountTasks) { this.stockCountTasks = stockCountTasks; }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        if (accounts == null) {
            this.accounts = new ArrayList<>();
        } else {
            this.accounts = accounts;
        }
    }
}