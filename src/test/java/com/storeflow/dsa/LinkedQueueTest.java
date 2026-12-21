package com.storeflow.dsa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LinkedQueueTest {
    @Test
    void removesFirstMatchAndPreservesFifoOrder() {
        LinkedQueue<String> queue = new LinkedQueue<>();
        for (String value : new String[]{"A", "B", "C", "B", "D"}) {
            queue.enqueue(value);
        }
        assertTrue(queue.remove("B"));
        assertTrue(queue.remove("D"));
        queue.enqueue("E");
        assertFalse(queue.remove("X"));
        assertEquals(4, queue.size());
        assertEquals("A", queue.peek());
        for (String expected : new String[]{"A", "C", "B", "E"}) {
            assertEquals(expected, queue.dequeue());
        }
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        queue.enqueue("F");
        assertEquals("F", queue.peek());
        assertTrue(queue.remove("F"));
        queue.enqueue("G");
        assertEquals("G", queue.dequeue());
    }

    @Test
    void rejectsNullAndHandlesEmptyQueue() {
        LinkedQueue<String> queue = new LinkedQueue<>();
        assertThrows(NullPointerException.class, () -> queue.enqueue(null));
        assertNull(queue.dequeue());
        assertNull(queue.peek());
        assertFalse(queue.remove("A"));
        assertEquals(0, queue.size());
    }
}
