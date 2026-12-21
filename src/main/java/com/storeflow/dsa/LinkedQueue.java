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

    public void enqueue(T value) {
        Node<T> node = new Node<>(Objects.requireNonNull(value, "Phần tử không được null"));
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    public T peek() {
        return head == null ? null : head.value;
    }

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
            if (Objects.equals(current.value, value)) {
                unlink(previous, current);
                return true;
            }
            previous = current;
        }
        return false;
    }

    private void unlink(Node<T> previous, Node<T> current) {
        if (previous == null) {
            head = current.next;
        } else {
            previous.next = current.next;
        }
        // Khi xóa nút cuối, đuôi lùi về nút trước (null nếu hàng đợi vừa rỗng).
        if (current == tail) {
            tail = previous;
        }
        size--;
    }
}
