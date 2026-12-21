package com.storeflow.dsa;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MergeSortTest {
    private record Total(String id, int seconds) {}

    @Test
    void ordersMonthlyTotalsBySecondsThenId() {
        Total a = new Total("A", 60);
        Total b = new Total("B", 60);
        Total c = new Total("C", 90);
        List<Total> input = List.of(b, a, c);
        Comparator<Total> bySeconds = Comparator.comparingInt(Total::seconds).reversed();
        assertEquals(List.of(c, a, b), MergeSort.sort(input, bySeconds.thenComparing(Total::id)));
        assertEquals(List.of(c, b, a), MergeSort.sort(input, bySeconds));
        assertEquals(List.of(b, a, c), input);
    }

    @Test
    void handlesEmptyAndSingleElementLists() {
        Comparator<Integer> order = Comparator.naturalOrder();
        assertEquals(List.of(), MergeSort.sort(List.of(), order));
        assertEquals(List.of(1), MergeSort.sort(List.of(1), order));
    }
}
