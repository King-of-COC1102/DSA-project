package com.storeflow.repository;

import com.storeflow.domain.entity.Account;
import com.storeflow.dsa.HashTable;
import java.util.List;

public class AccountRepository {
    private final HashTable<String, Account> accounts = new HashTable<>();

    // Nạp bộ dữ liệu có sẵn một lần lúc khởi động
    public void loadAll(List<Account> initialAccounts) {
        for (Account account : initialAccounts) {
            accounts.put(account.getUsername(), account);
        }
    }

    // Thêm một tài khoản trong lúc chương trình đang chạy
    public boolean add(Account account) {
        String username = account.getUsername();

        if (accounts.containsKey(username)) {
            return false;
        }

        accounts.put(username, account);
        return true;
    }

    public Account findByUsername(String username) {
        return accounts.getValue(username);
    }
}