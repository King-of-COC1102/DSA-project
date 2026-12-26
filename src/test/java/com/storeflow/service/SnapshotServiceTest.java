package com.storeflow.service;

import com.storeflow.domain.entity.Account;
import com.storeflow.domain.enums.Role;
import com.storeflow.persistence.JsonSnapshotRepository;
import com.storeflow.persistence.StoreSnapshot;
import com.storeflow.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SnapshotServiceTest {
    @Test
    void savesInventoryWithOriginalAccounts(@TempDir Path directory) throws IOException {
        Path file = Files.copy(Path.of("data/store.json"), directory.resolve("store.json"));
        JsonSnapshotRepository disk = spy(new JsonSnapshotRepository(file));
        AccountRepository accounts = new AccountRepository();
        InventoryService inventory = new InventoryService();
        SnapshotService service = new SnapshotService(disk, inventory, accounts);

        service.init();
        assertEquals(Role.OWNER, accounts.findByUsername("tai").getRole());
        assertTrue(accounts.add(new Account("session-only", null, null, Role.EMPLOYEE, true)));
        assertNotNull(accounts.findByUsername("session-only"));
        int originalItems = inventory.getAllItems().size();
        inventory.addItem("TEST-ONLY", "Mẫu", "cái", 1, 2, Instant.now());
        service.saveSnapshot(Instant.now());
        verify(disk, times(1)).load();

        StoreSnapshot saved = disk.load().orElseThrow();
        assertEquals(10, saved.getAccounts().size());
        assertEquals(originalItems + 1, saved.getStockItems().size());
        assertTrue(service.restoreSnapshot());
        assertNull(accounts.findByUsername("session-only"));
        assertNotNull(accounts.findByUsername("tai"));
        assertNotNull(inventory.findItemById("TEST-ONLY"));
    }
}
