package com.storeflow.dsa;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.function.BiConsumer;

public class HashTable<K, V> {

    // Số lượng bucket ban đầu
    private static final int INITIAL_CAPACITY = 26;

    // Ngưỡng hệ số tải
    private static final double LOAD_FACTOR = 0.75;

    // Lưu một cặp key - value
    private static final class Entry<K, V> {

        final K key;
        V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    // Mảng động hai chiều lưu toàn bộ dữ liệu
    private ArrayList<ArrayList<Entry<K, V>>> buckets;

    // Tổng số phần tử
    private int size;

    // Theo dõi thay đổi cấu trúc khi duyệt - modification Count
    private int modCount;

    // Constructor mặc định
    public HashTable() {
        this(INITIAL_CAPACITY);
    }

    // Constructor truyền số lượng bucket
    public HashTable(int initialCapacity) {

        if (initialCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Số bucket phải lớn hơn 0"
            );
        }

        buckets = createBuckets(initialCapacity);
    }

    // 1. Khởi tạo các bucket rỗng
    private ArrayList<ArrayList<Entry<K, V>>> createBuckets(int capacity) {

        ArrayList<ArrayList<Entry<K, V>>> table
                = new ArrayList<>(capacity);

        for (int i = 0; i < capacity; i++) {
            table.add(new ArrayList<>());
        }
        return table;
    }
    // 2. tìm entry
    private Entry<K,V> findEntry(K key)
    {
        if  (key == null) {
            return null;
        }
        for (var entry : buckets.get(index(key, capacity()))) {
            if (entry.key.equals(key)) {
                return entry;
            }
        }
        return null;
    }
    // 3. Hàm tính vị trí bucket
    private int index(K key, int capacity) {

        if (key == null) {
            throw new IllegalArgumentException("Key không được null");
        }
        // do hashcode có thể âm nên cần check m < 0
        int m = key.hashCode() % capacity;
        if (m < 0)
            m += capacity;

        return m;
    }

    // 4. Thêm hoặc cập nhật phần tử
    public V put(K key, V value) {

        if (key == null) {
            throw new IllegalArgumentException("Key không được null");
        }
        if (value == null) {
            throw new IllegalArgumentException("Value không được null");
        }

        // Key đã tồn tại thì cập nhật
        Entry<K, V> existing = findEntry(key);
        if (existing != null) {
            V oldValue = existing.value;
            existing.value = value;
            return oldValue;
        }

        // Kiểm tra hệ số tải trước khi thêm
        if (size + 1.0 > capacity() * LOAD_FACTOR) {
            rehash();
        }

        // Tính index sau khi (có thể) băm lại
        buckets.get(index(key, capacity())).add(new Entry<>(key, value));
        size++;
        modCount++;
        return null;
    }

    // 5. Tìm kiếm theo key
    public V getValue(K key) {
        Entry<K, V> entry = findEntry(key);
        return entry == null ? null : entry.value;
    }

    // 6. Kiểm tra key tồn tại
    public boolean containsKey(K key) {
        return findEntry(key) != null;
    }

    // 7. Xóa phần tử theo key
    public V remove(K key) {

        if (key == null) {
            return null;
        }

        ArrayList<Entry<K, V>> bucket = buckets.get(index(key, capacity()));

        for (int j = 0; j < bucket.size(); j++) {
            if (bucket.get(j).key.equals(key)) {
                Entry<K, V> removed = bucket.remove(j);
                size--;
                modCount++;
                return removed.value;
            }
        }
        return null;
    }
    // 8. Mở rộng và băm lại
    private void rehash() {

        // Tăng gấp đôi số bucket và ném ra lỗi nếu vượt int max value
        int newCapacity = Math.multiplyExact(
                capacity(), 2
        );

        // Khởi tạo bảng băm mới
        ArrayList<ArrayList<Entry<K, V>>> newBuckets
                = createBuckets(newCapacity);

        // Duyệt từng bucket cũ
        for (var bucket : buckets) {

            // Duyệt từng phần tử trong bucket
            for (var entry : bucket) {

                // Tính lại index
                int newIndex = index(
                        entry.key, newCapacity
                );

                // Đưa phần tử vào bucket mới
                newBuckets.get(newIndex).add(entry);
            }
        }

        // Thay thế bảng cũ
        buckets = newBuckets;

        // Giữ nguyên size
    }

    // 9. Duyệt toàn bộ bảng băm và làm việc với từng entry (tùy nhu cầu)
    public void forEach(BiConsumer<K, V> action) {

        if (action == null)
        {
            throw new IllegalArgumentException("action không được null");
        }

        int expectedModCount = modCount;

        for (var bucket : buckets) {

            for (var entry : bucket) {
                action.accept(entry.key, entry.value);

                // Phát hiện thêm, xóa trong lúc duyệt
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException("Đã có thay đổi !!!");
                }
            }
        }
    }

    // 10. Lấy số lượng phần tử
    public int size() {
        return size;
    }

    // 11. Lấy số lượng bucket
    public int capacity() {
        return buckets.size();
    }

    // 12. Tính hệ số tải hiện tại
    public double loadFactor() {
        return (double) size / capacity();
    }

    // 13. Kiểm tra bảng rỗng
    public boolean isEmpty() {
        return size == 0;
    }

    // 14. Xóa toàn bộ dữ liệu
    public void clear() {

        if (isEmpty()) {
            return;
        }

        for (var bucket : buckets) {
            bucket.clear();
        }

        size = 0;
        modCount++;
    }
}