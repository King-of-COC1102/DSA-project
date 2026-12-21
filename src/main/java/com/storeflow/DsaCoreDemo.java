package com.storeflow;

import com.storeflow.dsa.AvlTree;
import com.storeflow.dsa.HashTable;
import com.storeflow.dsa.IndexedMaxHeap;
import com.storeflow.dsa.LinkedQueue;
import com.storeflow.dsa.MergeSort;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DsaCoreDemo {
    // Cùng một bộ mã và giá trị mẫu cho cả năm phép thử độc lập.
    private record Sample(String id, int value) {}

    public static void main(String[] args) {
        List<Sample> data = List.of(
                new Sample("A01", 40), new Sample("A02", 70), new Sample("A03", 20),
                new Sample("A04", 90), new Sample("A05", 50), new Sample("A06", 30),
                new Sample("A07", 80), new Sample("A08", 10), new Sample("A09", 60),
                new Sample("A10", 70));
        System.out.println("Dữ liệu mẫu (mã, giá trị): " + data);
        hashTable(data);
        avlTree(data);
        queue(data);
        heap(data);
        mergeSort(data);
    }

    private static void hashTable(List<Sample> data) {
        System.out.println("\nTài | MC1 | HashTable — bảng băm dùng danh sách liên kết xử lý va chạm");
        HashTable<String, Integer> table = new HashTable<>(4);
        data.forEach(row -> table.put(row.id(), row.value()));
        check("Tra mã A07", 80, table.getValue("A07"));
        table.put("A07", 85);
        check("Cập nhật A07", 85, table.getValue("A07"));
        check("Số mã sau cập nhật", 10, table.size());
        table.remove("A07");
        check("Tìm A07 sau khi xóa", false, table.containsKey("A07"));
    }

    private static void avlTree(List<Sample> data) {
        System.out.println("\nQuang | MC2 | AvlTree — cây tìm kiếm nhị phân tự cân bằng AVL");
        AvlTree<String, Integer> tree = new AvlTree<>(String::compareTo);
        // Chèn mã tăng dần để cây phải tự cân bằng khi thêm nút.
        data.forEach(row -> tree.put(row.id(), row.value()));
        check("Cân bằng sau khi chèn 10 mã", true, tree.isBalanced());
        check("Truy vấn [A03, A06)", List.of(20, 90, 50), tree.range("A03", "A06"));
        tree.remove("A04");
        check("Truy vấn lại sau khi xóa A04", List.of(20, 50), tree.range("A03", "A06"));
        check("Cân bằng sau khi xóa", true, tree.isBalanced());
    }

    private static void queue(List<Sample> data) {
        System.out.println("\nSỹ | SC1 | LinkedQueue — hàng đợi FIFO bằng danh sách liên kết");
        LinkedQueue<String> queue = new LinkedQueue<>();
        data.forEach(row -> queue.enqueue(row.id()));
        check("Người đầu hàng", "A01", queue.peek());
        check("Hủy lượt A02", true, queue.remove("A02"));
        check("Lấy người đầu tiên", "A01", queue.dequeue());
        check("Người kế tiếp sau khi hủy", "A03", queue.peek());
        check("Số người còn chờ", 8, queue.size());
    }

    private static void heap(List<Sample> data) {
        System.out.println("\nTuấn Anh | SC2 | IndexedMaxHeap — heap cực đại có chỉ mục theo mã");
        IndexedMaxHeap<Integer> heap = new IndexedMaxHeap<>(Integer::compare);
        data.forEach(row -> heap.upsert(row.id(), row.value()));
        check("Ưu tiên cao nhất ban đầu", 90, heap.peek());
        heap.upsert("A03", 95);
        check("Sau khi tăng ưu tiên A03", 95, heap.peek());
        heap.upsert("A03", 15);
        check("Sau khi giảm ưu tiên A03", 90, heap.peek());
        heap.remove("A04");
        check("Sau khi xóa A04 ở đỉnh", 80, heap.peek());
    }

    private static void mergeSort(List<Sample> data) {
        System.out.println("\nSỹ | SC3 | MergeSort — sắp xếp trộn");
        // Xem giá trị mẫu là tổng giây, nếu bằng nhau thì mã nhỏ hơn đứng trước.
        Comparator<Sample> order = Comparator.comparingInt(Sample::value).reversed()
                .thenComparing(Sample::id);
        List<String> rankedIds = MergeSort.sort(data, order).stream().map(Sample::id).toList();
        check("Xếp theo tổng giây giảm dần rồi mã tăng dần",
                List.of("A04", "A07", "A02", "A10", "A09", "A05", "A01", "A06", "A03", "A08"),
                rankedIds);
    }

    private static void check(String operation, Object expected, Object actual) {
        boolean passed = Objects.equals(expected, actual);
        System.out.printf("[%s] %s | Mong đợi: %s | Thực tế: %s%n",
                passed ? "ĐẠT" : "LỖI", operation, expected, actual);
        if (!passed) {
            throw new AssertionError(operation);
        }
    }
}
