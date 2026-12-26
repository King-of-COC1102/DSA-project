package com.storeflow.repository;

import com.storeflow.domain.entity.Account;
import com.storeflow.dsa.HashTable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.function.BiConsumer;

@Repository
public class AccountRepository {
    private HashTable<String, Account> accounts = new HashTable<>();

    // Nạp bộ dữ liệu có sẵn một lần lúc khởi động
    public void loadAll(List<Account> initialAccounts) {
        HashTable<String, Account> accountsFromSnapshot = new HashTable<>();
        for (Account account : initialAccounts) {
            String username = normalizeUsername(account.getUsername());

            if (accountsFromSnapshot.containsKey(username)) {
                continue;
            }
            account.setUsername(username);
            accountsFromSnapshot.put(username, account);
        }

        // Chỉ thay bảng đang dùng sau khi nạp thành công toàn bộ danh sách.
        accounts = accountsFromSnapshot;
    }

    // kiểm tra username có rỗng hoặc toàn khoảng trắng hay không
    private String normalizeUsername(String username) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username không được để trống"
            );
        }
        return username.strip();
    }

    // Thêm một tài khoản trong lúc chương trình đang chạy
    public boolean add(Account account) {
        String username = normalizeUsername(account.getUsername());

        if (accounts.containsKey(username)) {
            return false;
        }
        account.setUsername(username);
        accounts.put(username, account);
        return true;
    }

    // Cập nhật tài khoản, đã có thì thay thế, chưa có thì tạo mới
    public void save(Account account) {
        String username = normalizeUsername(account.getUsername());

        account.setUsername(username);
        accounts.put(username, account);
    }

    // Tìm kiếm tài khoản - account theo username
    public Account findByUsername(String username) {
        username = normalizeUsername(username);
        return accounts.getValue(username);
    }

    // Làm việc với từng account bằng cách truyền 1 action
    public void forEach(BiConsumer<String, Account> action) {
        accounts.forEach(action);
    }
}
