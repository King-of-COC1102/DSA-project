package com.storeflow.dsa;

/**
 * Hàng đợi (vào trước, ra trước) bằng danh sách liên kết đơn.
 *
 *   head              tail
 *    [A] -> [B] -> [C] -> null
 *    ra ở đây          vào ở đây
 */
public class LinkedQueue<T> {
    // Mỗi nút giữ một giá trị và trỏ tới nút đứng sau.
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

    // Ví dụ: [A, B, C] -> 3
    public int size() {
        return size;
    }

    // Ví dụ: [] -> true, [A] -> false
    public boolean isEmpty() {
        return head == null;
    }

    // Thêm phần tử vào cuối, nối với tail
    // Ví dụ: [A, B] enqueue("C") -> [A, B, C]
    //        []     enqueue("A") -> [A], head và tail cùng là A
    //        enqueue(null)       -> ném IllegalArgumentException
    public void enqueue(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Phần tử không được null");
        }
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = node;       // hàng rỗng: nút mới là đầu
        } else {
            tail.next = node;  // nối sau nút cuối
        }
        tail = node;
        size++;
    }

    // Xem đỉnh (Head), không xóa
    // Ví dụ: [A, B] -> trả về A, hàng vẫn là [A, B]
    //        []     -> null
    public T peek() {
        return head == null ? null : head.value;
    }

    // Xóa phần tử đầu và trả ra nó
    // Ví dụ: [A, B, C] -> trả về A, còn [B, C]
    //        []        -> null
    public T dequeue() {
        if (head == null) {
            return null;
        }
        T value = head.value;  // giữ giá trị trước khi gỡ nút
        unlink(null, head);    // null: không có nút nào đứng trước head
        return value;
    }

    // Nếu giá trị xuất hiện nhiều lần, chỉ xóa nút đầu tiên khớp.
    // Ví dụ: [A, B, A] remove("A") -> true,  còn [B, A]
    //        [A, B]    remove("X") -> false, giữ nguyên
    public boolean remove(T value) {
        Node<T> previous = null;
        for (Node<T> current = head; current != null; current = current.next) {
            if (current.value.equals(value)) {
                unlink(previous, current);
                return true;
            }
            previous = current;  // nhớ nút này trước khi bước tiếp
        }
        return false;
    }

    // dùng chung cho cả dequeue và remove
    // Ví dụ với [A, B, C]:
    //   xóa A: head chuyển sang B        -> [B, C]
    //   xóa B: A.next = C                -> [A, C]
    //   xóa C: B.next = null, tail = B   -> [A, B]
    private void unlink(Node<T> previous, Node<T> current) {
        // Xóa nút đầu
        if (previous == null) {
            head = current.next;
        } else { // Xóa nút giữa hoặc nút cuối
            previous.next = current.next;
        }
        // Khi xóa nút cuối, đuôi lùi về nút trước (null nếu hàng đợi vừa rỗng).
        if (current == tail) {
            tail = previous;
        }
        size--;
    }

    // Xóa sạch hàng đợi, các nút cũ sẽ được Garbage Collector dọn.
    // Ví dụ: [A, B, C] -> [], size = 0
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }
}