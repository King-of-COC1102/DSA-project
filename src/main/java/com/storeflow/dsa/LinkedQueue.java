package com.storeflow.dsa;

import java.util.Objects;

public class LinkedQueue<T> {
    private static final class Node<T> {
        final T value;
        Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }

    // Thêm phần tử vào cuối, nối với tail
    public void enqueue(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Phần tử không được null");
        }
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    // Xem đỉnh (Head)
    public T peek() {
        return head == null ? null : head.value;
    }

    // Xóa tử đầu và trả ra nó
    public T dequeue() {
        if (head == null) {
            return null;
        }
        T value = head.value;
        unlink(null, head);
        return value;
    }

    // Nếu giá trị xuất hiện nhiều lần, chỉ xóa nút đầu tiên khớp.
    public boolean remove(T value) {
        Node<T> previous = null;
        for (Node<T> current = head; current != null; current = current.next) {
            if (current.value.equals(value)) {
                unlink(previous, current);
                return true;
            }
            previous = current;
        }
        return false;
    }

    // dùng chung cho cả dequeue và remove
    private void unlink(Node<T> previous, Node<T> current) {
        // Xóa nút đầu
        if (previous == null) {
            head = current.next;
        } else { // Xóa nút giữa
            previous.next = current.next;
        }
        // Khi xóa nút cuối, đuôi lùi về nút trước (null nếu hàng đợi vừa rỗng).
        if (current == tail) {
            tail = previous;
        }
        size--;
    }
}
