package com.storeflow.service;

import com.storeflow.domain.entity.Account;
import com.storeflow.repository.AccountRepository;
import com.storeflow.persistence.JsonSnapshotRepository;
import com.storeflow.persistence.StoreSnapshot;
import com.storeflow.repository.SnapshotRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Điều phối quá trình chụp dữ liệu nhất quán trên RAM để lưu xuống ổ cứng
 * và khôi phục lại toàn bộ dữ liệu cùng các chỉ mục khi hệ thống khởi động lại.
 */
@Service
public class SnapshotService {

    private final SnapshotRepository snapshotRepository;
    private final InventoryService inventoryService;
    private final AccountRepository accountRepository;
    private boolean restoreFailed;
    private List<Account> accountsFromLastSnapshot = new ArrayList<>();

    /**
     * Constructor dùng cho Spring Boot: tự động trỏ tới file data/store.json.
     */
    @Autowired
    public SnapshotService(InventoryService inventoryService, AccountRepository accountRepository) {
        this(new JsonSnapshotRepository(Paths.get("data/store.json")), inventoryService, accountRepository);
    }

    public SnapshotService(InventoryService inventoryService) {
        this(inventoryService, new AccountRepository());
    }

    /**
     * Constructor dùng cho Unit Test (truyền repository giả lập).
     */
    public SnapshotService(SnapshotRepository snapshotRepository, InventoryService inventoryService) {
        this(snapshotRepository, inventoryService, new AccountRepository());
    }

    public SnapshotService(SnapshotRepository snapshotRepository, InventoryService inventoryService,
                           AccountRepository accountRepository) {
        this.accountRepository = Objects.requireNonNull(accountRepository, "accountRepository must not be null");
        this.snapshotRepository = Objects.requireNonNull(snapshotRepository, "snapshotRepository must not be null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
    }

    /**
     * Tự động chạy khi vừa bật StoreFlowApplication để khôi phục dữ liệu từ data/store.json.
     */
    @PostConstruct
    public void init() {
        try {
            restoreSnapshot();
        } catch (IOException e) {
            System.err.println("Không thể khôi phục dữ liệu: " + e.getMessage());
        }
    }

    /**
     * Thu thập toàn bộ dữ liệu gốc hiện tại trên RAM và lưu xuống file thông qua {@link SnapshotRepository}.
     */
    public synchronized StoreSnapshot saveSnapshot(Instant now) throws IOException {
        if (restoreFailed) {
            throw new IOException("Không thể lưu khi khôi phục snapshot thất bại");
        }
        // Khi lưu kho, dùng lại các tài khoản đã đọc từ file lúc khởi động.
        List<Account> accountsToSave = copyAccounts(accountsFromLastSnapshot);
        StoreSnapshot snapshot = new StoreSnapshot(
                now,
                inventoryService.getAllItems(),
                inventoryService.getMovements(),
                inventoryService.getAllCountTasks(),
                accountsToSave
        );
        snapshotRepository.save(snapshot);
        return snapshot;
    }

    /**
     * Đọc bản chụp từ ổ cứng (nếu có) và khôi phục lại toàn bộ dữ liệu
     * cùng các cấu trúc chỉ mục (như {@code IndexedMaxHeap}) trên RAM.
     */
    public synchronized boolean restoreSnapshot() throws IOException {
        // Chặn ghi đè file nếu quá trình đọc hoặc nạp dữ liệu bị lỗi giữa chừng.
        restoreFailed = true;
        Optional<StoreSnapshot> loaded = snapshotRepository.load();
        if (loaded.isEmpty()) {
            restoreFailed = false;
            return false;
        }
        StoreSnapshot snapshot = loaded.get();
        inventoryService.restoreFromSnapshot(
                snapshot.getStockItems(),
                snapshot.getStockMovements(),
                snapshot.getStockCountTasks()
        );
        List<Account> accountsFromFile = snapshot.getAccounts();
        accountRepository.loadAll(accountsFromFile);
        accountsFromLastSnapshot = copyAccounts(accountsFromFile);
        restoreFailed = false;
        return true;
    }

    // Giữ riêng tài khoản đã đọc để các thay đổi trong phiên không ghi đè bản gốc.
    private static List<Account> copyAccounts(List<Account> accounts) {
        List<Account> copies = new ArrayList<>();
        for (Account original : accounts) {
            Account copy = new Account(
                    original.getUsername(),
                    original.getPasswordHash(),
                    original.getEmployeeId(),
                    original.getRole(),
                    original.isActive()
            );
            copies.add(copy);
        }
        return copies;
    }
}
