package com.storeflow.domain.entity;

import java.time.LocalDate;
import java.util.List;

public class Shift {
    private final String id;
    private final LocalDate date;
    private final int slot;
    private final int capacity;
    private List<String> confirmedIds;

    public Shift(String id, LocalDate date, int slot, int capacity) {
        this(id, date, slot, capacity, List.of());
    }

    public Shift(String id, LocalDate date, int slot, int capacity, List<String> confirmedIds) {
        if (capacity < 1 || capacity > 2) {
            throw new IllegalArgumentException("Capacity must be 1 or 2");
        }
        this.id = id;
        this.date = date;
        this.slot = slot;
        this.capacity = capacity;
        setConfirmedIds(confirmedIds);
    }

    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public int getSlot() { return slot; }
    public int getCapacity() { return capacity; }
    public List<String> getConfirmedIds() { return confirmedIds; }

    public final void setConfirmedIds(List<String> confirmedIds) {
        List<String> ids = List.copyOf(confirmedIds);
        if (ids.size() > capacity || ids.stream().distinct().count() != ids.size()) {
            throw new IllegalArgumentException("Invalid confirmed registrations");
        }
        this.confirmedIds = ids;
    }
}
