package com.storeflow.dsa;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class MergeSort {
    public static <T> List<T> sort(List<T> values, Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "Comparator không được null");
        // Sao chép sang mảng động để truy cập theo chỉ số O(1) và giữ nguyên đầu vào.
        List<T> result = new ArrayList<>(values);
        List<T> buffer = new ArrayList<>(result);
        sortRange(result, buffer, 0, result.size(), comparator);
        return result;
    }

    private static <T> void sortRange(List<T> values, List<T> buffer, int start, int end,
                                      Comparator<? super T> comparator) {
        if (end - start < 2) {
            return;
        }
        int middle = start + (end - start) / 2;
        sortRange(values, buffer, start, middle, comparator);
        sortRange(values, buffer, middle, end, comparator);

        // Đọc hai nửa đã xếp từ bộ đệm để tránh ghi đè phần tử chưa xét.
        for (int i = start; i < end; i++) {
            buffer.set(i, values.get(i));
        }
        int left = start;
        int right = middle;
        for (int i = start; i < end; i++) {
            // Ưu tiên bên trái khi bằng nhau để giữ thứ tự ban đầu.
            if (right == end || (left < middle && comparator.compare(buffer.get(left), buffer.get(right)) <= 0)) {
                values.set(i, buffer.get(left++));
            } else {
                values.set(i, buffer.get(right++));
            }
        }
    }
}
