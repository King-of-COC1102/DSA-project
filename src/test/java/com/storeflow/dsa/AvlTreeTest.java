
//PHẦN TEST NÀY T DÙNG AI
package com.storeflow.dsa;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class AvlTreeTest {

    private AvlTree<Integer, String> newTree() {
        return new AvlTree<>((a, b) -> a.compareTo(b));
    }

    @Test void rotateRR() {
        var t = newTree(); t.put(1, "a"); t.put(2, "b"); t.put(3, "c");
        assertEquals(2, t.height()); assertTrue(t.isBalanced());
    }

    @Test void rotateLL() {
        var t = newTree(); t.put(3, "c"); t.put(2, "b"); t.put(1, "a");
        assertEquals(2, t.height()); assertTrue(t.isBalanced());
    }

    @Test void rotateLR() {
        var t = newTree(); t.put(3, "c"); t.put(1, "a"); t.put(2, "b");
        assertEquals(2, t.height()); assertTrue(t.isBalanced());
    }

    @Test void rotateRL() {
        var t = newTree(); t.put(1, "a"); t.put(3, "c"); t.put(2, "b");
        assertEquals(2, t.height()); assertTrue(t.isBalanced());
    }

    @Test void sequentialInsertStaysBalanced() {
        var t = newTree();
        for (int i = 1; i <= 1000; i++) t.put(i, "v" + i);
        assertEquals(1000, t.size());
        assertTrue(t.isBalanced());
        assertTrue(t.height() <= 14);
    }

    @Test void putSameKeyOverwrites() {
        var t = newTree(); t.put(1, "a"); t.put(1, "b");
        assertEquals(1, t.size()); assertEquals("b", t.get(1));
    }

    @Test void removeKeepsBalance() {
        var t = newTree();
        for (int i = 1; i <= 100; i++) t.put(i, "v" + i);
        for (int i = 1; i <= 100; i += 2) t.remove(i);
        assertEquals(50, t.size());
        assertTrue(t.isBalanced());
        assertNull(t.get(1));
        assertEquals("v2", t.get(2));
    }

    @Test void removeNodeWithTwoChildren() {
        var t = newTree();
        for (int k : new int[]{50, 30, 70, 20, 40, 60, 80}) t.put(k, "v" + k);
        t.remove(50);
        assertNull(t.get(50));
        assertEquals(6, t.size());
        assertTrue(t.isBalanced());
        assertEquals(List.of("v20", "v30", "v40", "v60", "v70", "v80"), t.range(0, 100));
    }

    @Test void removeMissingDoesNothing() {
        var t = newTree(); t.put(1, "a"); t.remove(99);
        assertEquals(1, t.size());
    }

    @Test void rangeIsHalfOpenAndSorted() {
        var t = newTree();
        for (int i = 10; i >= 1; i--) t.put(i, "v" + i);
        assertEquals(List.of("v3", "v4", "v5"), t.range(3, 6));
        assertTrue(t.range(100, 200).isEmpty());
    }

    @Test void randomOperationsStayValid() {
        var t = newTree();
        Random rnd = new Random(42);
        for (int i = 0; i < 5000; i++) {
            int k = rnd.nextInt(500);
            if (rnd.nextBoolean()) t.put(k, "v" + k); else t.remove(k);
            assertTrue(t.isBalanced());
        }
    }
}