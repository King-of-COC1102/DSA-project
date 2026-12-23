package com.storeflow.dsa;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sắp xếp trộn: chia đôi đến khi mỗi phần còn 1 phần tử, rồi gộp dần lại.

 *   [5, 2, 4, 1, 3]
 *   chia: [5, 2] và [4, 1, 3]
 *   xếp:  [2, 5] và [1, 3, 4]
 *   gộp:  [1, 2, 3, 4, 5]
 */
public class MergeSort {
    /**
     * Trả về danh sách mới đã xếp, danh sách gốc giữ nguyên.
     * <T> khai báo kiểu giữ chỗ, List<T> là kiểu trả về.

     * Ví dụ:
     *   sort(List.of(3, 1, 2), Comparator.naturalOrder())   -> [1, 2, 3]
     *   sort(List.of(3, 1, 2), Comparator.reverseOrder())   -> [3, 2, 1]
     *   sort(List.of("ccc", "a", "bb"),
     *        Comparator.comparing(String::length))          -> [a, bb, ccc]
     *   sort(List.of(), Comparator.naturalOrder())          -> []
     */
    public static <T> List<T> sort(List<T> values, Comparator<? super T> comparator) {

        // Không có comparator thì không biết ai đứng trước.
        if(comparator == null) {
            throw  new IllegalArgumentException("comparator cannot be null");
        }

        // Sao chép sang mảng động để truy cập theo chỉ số O(1) và giữ nguyên đầu vào.
        List<T> result = new ArrayList<>(values);
        List<T> buffer = new ArrayList<>(result);
        // Xếp toàn bộ, ví dụ 5 phần tử thì đoạn là [0, 5).
        sortRange(result, buffer, 0, result.size(), comparator);
        return result;
    }

    /**
     * Xếp đoạn [start, end): tính start, không tính end.
     * Ví dụ [2, 5) là các vị trí 2, 3, 4.
     */
    private static <T> void sortRange(List<T> values, List<T> buffer, int start, int end,
                                      Comparator<? super T> comparator) {
        // Đoạn có 0 hoặc 1 phần tử thì đã xếp sẵn, ví dụ [3, 4).
        if (end - start < 2) {
            return;
        }
        // Ví dụ start = 2, end = 5 thì middle = 3.
        int middle = start + (end - start) / 2;
        // Xếp xong nửa trái, rồi nửa phải, sau đó mới gộp.
        sortRange(values, buffer, start, middle, comparator);
        sortRange(values, buffer, middle, end, comparator);

        // Đọc hai nửa đã xếp từ bộ đệm để tránh ghi đè phần tử chưa xét.
        for (int i = start; i < end; i++) {
            buffer.set(i, values.get(i));
        }
        int left = start;    // đầu nửa trái
        int right = middle;  // đầu nửa phải
        // Ví dụ gộp [2, 5] với [1, 3, 4]:
        //   lấy 1 (phải), 2 (trái), 3 (phải), 4 (phải), 5 (trái)

        /*
         * [Left -> middle  ] Middle [right -> End]

         * Gộp bằng cách so left (trong khoảng left -> middle) với right (trong khoảng right -> end)
         */
        for (int i = start; i < end; i++) {
            // Ưu tiên bên trái khi bằng nhau để giữ thứ tự ban đầu.
            // right == end: bên phải đã hết, lấy bên trái mà không so sánh.
            // left == middle: bên trái đã hết, rơi xuống else.
            if (right == end || (left < middle && comparator.compare(buffer.get(left), buffer.get(right)) <= 0)) {
                values.set(i, buffer.get(left++));
            } else {
                values.set(i, buffer.get(right++));
            }
        }
    }
}