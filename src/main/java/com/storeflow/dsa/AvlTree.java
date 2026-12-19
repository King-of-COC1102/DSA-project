package com.storeflow.dsa;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AvlTree<K,V> {
    //KHỞI TẠO NODE
    private static class Node<K,V> {
        K key; //Khóa
        V value; //Giá trị
        Node<K,V> left,right; //Node trái-phải
        int height; //Chiều cao của node
        Node(K key,V value) {
            this.key=key;
            this.value=value;
            this.height=1;
        }
    }
    private Node<K,V> root; //Node gốc
    private int size; //Số lượt node
    private final Comparator<K> cmp; //Hàm so sánh key
    public AvlTree(Comparator<K> cmp) {
        this.cmp=cmp;
    }
    //CÁC HÀM CƠ BẢN
    //Lấy số lượng node
    public int size() {
        return size;
    }
    //Lấy chiều cao cây
    public int height() {
        return getHeight(root);
    }
    //Lấy chiều cao của 1 node
    private int getHeight(Node<K,V> P) {
        if(P==null) {
            return 0;
        }
        return P.height;
    }
    //Hệ số cân bằng
    private int getBalance(Node<K,V> P) { //Lấy chiều cao để xét cân bằng
        if (P==null) {
            return 0;
        }
        return getHeight(P.left)-getHeight(P.right);
    }
    private void updateHeight(Node<K,V> P) { //Cập nhật chiều cao
        if (P==null) {
            return;
        }
        P.height=1+Math.max(getHeight(P.left),getHeight(P.right));
    }
    private void UpdateBalance(Node<K, V> P) {
        updateHeight(P);
    }

    private Node<K, V> CreateNode(K key, V value) { //Tạo node
        return new Node<>(key, value);
    }
    //XOAY AVL
    //Xoay trái (Lệch phải)
    //     p                q
    //      \              / \
    //       q     =>     p   c
    //      / \            \
    //     b   c            b
    private Node<K,V> leftRotate(Node<K,V> P) {
        Node<K,V> Q=P.right;
        // b chuyển từ trái của q sang phải của p
        P.right=Q.left;
        // p hạ xuống làm con trái của q
        Q.left=P;
        updateHeight(P); // p nằm dưới nên cập nhật trước
        updateHeight(Q);
        return Q; // q là gốc mới của nhánh này
    }
    //Xoay phải (Lệch trái) tương tự
    //
    //       p            q
    //      /            / \
    //     q     =>     a   p
    //    / \              /
    //   a   b            b
    private Node<K,V> rightRotate(Node<K,V> P) {
        Node<K,V> Q=P.left;
        P.left=Q.right; // b chuyển từ phải của q sang trái của p
        Q.right=P; // p hạ xuống làm con phải của q
        updateHeight(P);
        updateHeight(Q);
        return Q;
    }
    //CÂN BẰNG LẠI 1 NODE
    private Node<K,V> reBalance(Node<K,V> P) {
        updateHeight(P);
        int bf=getBalance(P); //Hệ số cân bằng
        if(bf>1) { //Lệch TRÁI
            if(getBalance(P.left)>=0) {
                return rightRotate(P); //LL: 1 lần xoay phải
            }
            P.left=leftRotate(P.left); //LR: xoay trái r phải
            return rightRotate(P);
        }
        if (bf < -1) {                                  // Lệch PHẢI
            if (getBalance(P.right) <= 0) {
                return leftRotate(P);                   // RR: 1 lần xoay trái
            }
            P.right = rightRotate(P.right);             // RL: xoay phải con trước
            return leftRotate(P);                       //     rồi xoay trái
        }
        return P;  // Đã cân bằng, giữ nguyên
    }
    //THÊM
    public void put(K key, V value) {
        root = put(root, key, value);
    }
    private Node<K, V> put(Node<K, V> p, K key, V value) {
        if (p == null) {                                // Tới chỗ trống: tạo node mới
            size++;
            return new Node<>(key, value);
        }
        int c = cmp.compare(key, p.key);
        if (c < 0) {
            p.left = put(p.left, key, value);           // nhỏ hơn: đi trái
        } else if (c > 0) {
            p.right = put(p.right, key, value);         // lớn hơn: đi phải
        } else {
            p.value = value;                            // trùng key: ghi đè
            return p;
        }
        return reBalance(p);                            // quay lui: cân bằng lại
    }
    //TÌM
    public V get(K key) {
        Node<K, V> p = root;                    // bắt đầu từ gốc
        while (p != null) {
            int c = cmp.compare(key, p.key);    //Trả về 1 số, ss key mới và key của node đang đứng
            if (c == 0) {
                return p.value;                 // đúng key: trả về
            } else if (c < 0) {
                p = p.left;                     // key nhỏ hơn: đi sang trái
            } else {
                p = p.right;                    // key lớn hơn: đi sang phải
            }
        }
        return null;                            // đi hết cây mà không thấy
    }
    //XÓA
    public void remove(K key) {
        root = remove(root, key);
    }

    // Tìm node nhỏ nhất của một nhánh: cứ đi trái tới khi hết đường
    private Node<K, V> findMin(Node<K, V> p) {
        while (p.left != null) {
            p = p.left;
        }
        return p;
    }

    private Node<K, V> remove(Node<K, V> p, K key) {
        if (p == null) {
            return null;                                // không có key này
        }
        int c = cmp.compare(key, p.key);
        if (c < 0) {
            p.left = remove(p.left, key);               // key nhỏ hơn: xóa bên trái
        } else if (c > 0) {
            p.right = remove(p.right, key);             // key lớn hơn: xóa bên phải
        } else {
            // Đã tìm thấy node p cần xóa. Có 4 trường hợp:
            if (p.left == null && p.right == null) {    // 1) là lá
                size--;
                return null;                            //    xóa luôn
            }
            if (p.left == null) {                       // 2) chỉ có con phải
                size--;
                return p.right;                         //    con phải thế chỗ p
            }
            if (p.right == null) {                      // 3) chỉ có con trái
                size--;
                return p.left;                          //    con trái thế chỗ p
            }
            // 4) có cả 2 con: lấy node nhỏ nhất bên phải thế chỗ p
            Node<K, V> m = findMin(p.right);
            p.key = m.key;                              //    chép key, value của m lên p
            p.value = m.value;
            p.right = remove(p.right, m.key);           //    rồi xóa m ở nhánh phải (tự size--)
        }
        return reBalance(p);                            // cân bằng lại trên đường quay lui
    }
    //TRUY VẤN KHOẢNG [lo, hi): lấy value của mọi key từ lo đến trước hi, theo thứ tự tăng dần
    public List<V> range(K lo, K hi) {
        List<V> out = new ArrayList<>();
        range(root, lo, hi, out);
        return out;
    }

    private void range(Node<K, V> p, K lo, K hi, List<V> out) {
        if (p == null) {
            return;
        }
        int l = cmp.compare(p.key, lo);                 // p so với cận dưới
        int h = cmp.compare(p.key, hi);                 // p so với cận trên
        if (l > 0) {
            range(p.left, lo, hi, out);                 // p còn lớn hơn lo: bên trái còn có thể có key hợp lệ
        }
        if (l >= 0 && h < 0) {
            out.add(p.value);                           // lo <= key < hi: lấy
        }
        if (h < 0) {
            range(p.right, lo, hi, out);                // p còn nhỏ hơn hi: bên phải còn có thể có key hợp lệ
        }
    }

    //KIỂM TRA CÂN BẰNG
    public boolean isBalanced() {
        return isBalanced(root);
    }

    private boolean isBalanced(Node<K, V> p) {
        if (p == null) {
            return true;
        }
        return Math.abs(getBalance(p)) <= 1 //Chênh lệch chiều cao hai bên không quá 1
                && p.height == 1 + Math.max(getHeight(p.left), getHeight(p.right)) //Số height lưu trong node có đúng không. Nếu quên cập nhật chiều cao thì hệ số cân bằng tính ra sẽ sai, và dòng này bắt được
                && isBalanced(p.left) //Toàn bộ nhánh trái cũng phải đạt
                && isBalanced(p.right); //Toàn bộ nhánh phải cũng phải đạt
    }

}
