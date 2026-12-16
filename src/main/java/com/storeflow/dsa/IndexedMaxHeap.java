package com.storeflow.dsa;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class IndexedMaxHeap<T> {
    // Mỗi phần tử trong Heap gồm: mã định danh (id) và giá trị (value)
    private static class Entry<T> {
        final String id;
        T value;

        private Entry(String id , T value) {
            this.id = id;
            this.value = value;
        }
    }
    // Mảng lưu cây nhị phân Max Heap (phần tử lớn nhất luôn ở vị trí 0)
    private final List<Entry<T>> heap = new ArrayList<>();


    // Bản đồ lưu vị trí hiện tại của từng id trong mảng heap (giúp tìm kiếm O(1))
    private final Map<String, Integer> indexById = new HashMap<>();


    // Bộ so sánh để quyết định phần tử nào lớn hơn (ưu tiên hơn)
    private final Comparator<T> comparator;

    public IndexedMaxHeap(Comparator<T> comparator) {
        this.comparator = Objects.requireNonNull(comparator,"comparator must not be null");
    }
    // Trả về số lượng phần tử hiện có trong heap
    public int size(){
        return heap.size();
    }

    // Kiểm tra heap có đang rỗng khôn
    public boolean isEmpty(){
        return heap.isEmpty();
    }

    // Kiểm tra một id đã tồn tại trong heap chưa
    public boolean contains(String id){
        return indexById.containsKey(id);
    }

    // Xem phần tử ưu tiên cao nhất (ở đỉnh heap, vị trí 0) mà không xóa. Độ phức tạp: O(1)
    public T peek(){
        if(heap.isEmpty()){
            return null;
        }

        return heap.get(0).value;


        
    }

    // Thêm mới (nếu id chưa có) hoặc cập nhật giá trị (nếu id đã có), rồi sắp xếp lại heap. Độ phức tạp: O(log n)
    public void upsert(String id, T value){
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(value, "value must not be null");

        Integer existingIndex = indexById.get(id);
        if(existingIndex == null){
            // Trường hợp 1: Chưa có -> thêm vào cuối mảng rồi đẩy lên đúng vị trí
            // Thêm mới vào cuối mảng rồi đẩy lên (siftUp)
            int newIndex = heap.size();
            heap.add(new Entry<>(id, value));
            indexById.put(id, newIndex);
            siftUp(newIndex);

        }else{
            // Trường hợp 2: Đã có -> cập nhật giá trị mới tại chỗ, rồi thử đẩy lên hoặc đẩy xuống
            heap.get(existingIndex).value = value;
            siftUp(existingIndex);
            siftDown(existingIndex);
        }
    }

    // Xóa một phần tử bất kỳ theo id. Độ phức tạp: O(log n)
    public T remove(String id){
        Integer index = indexById.get(id);
        if(index == null){
            return null;// Không tìm thấy id
        }
        int lastIndex = heap.size() - 1;
        T removedValue = heap.get(index).value; // Lưu lại giá trị sắp xóa để trả về
        // Nếu phần tử cần xóa nằm ở cuối mảng thì chỉ cần xóa luôn
        if(index == lastIndex){
            heap.remove(lastIndex);
            indexById.remove(id);
            return removedValue;

        }
        // Nếu nằm ở giữa: đổi chỗ nó với phần tử cuối mảng, rồi xóa phần tử cuối
        swap(index, lastIndex);
        heap.remove(lastIndex);
        indexById.remove(id);

        // Phần tử mới được đưa lên vị trí index có thể lớn hơn cha hoặc nhỏ hơn con -> cân bằng lại
        if (index < heap.size()){
            siftUp(index);
            siftDown(index);

        }
        return removedValue;

    }
    // Đẩy phần tử ở vị trí idx đi lên trên nếu nó lớn hơn node cha
    private void siftUp(int idx){
        while(idx > 0){
            int parent = (idx-1) / 2; // Công thức tìm vị trí node cha
            if(compare(idx,parent) <= 0){
                break;// Đã nhỏ hơn hoặc bằng cha -> dừng lại
            }
            swap(idx ,parent);
            idx = parent;// Tiếp tục kiểm tra ở vị trí mới
        }

    }
    // Đẩy phần tử ở vị trí idx đi xuống dưới nếu nó nhỏ hơn node con lớn nhất
    private void siftDown(int idx){
        int n = heap.size();
        while (true){
            int left = 2 * idx + 1; // Vị trí con trái
            int right = 2 * idx + 2;// Vị trí con phải
            int largest = idx;// Giả sử hiện tại là lớn nhất
// So sánh với con trái
            if (left < n && compare(left , largest) > 0 ){
                largest = left;
            }
            // So sánh với con phải
            if (right < n && compare(right,largest) > 0 ){
                largest = right;
            }
            // Nếu không có con nào lớn hơn nữa -> đúng vị trí rồi, dừng lại
            if (largest == idx){
                break;
            }
            swap(idx,largest);
            idx = largest;// Tiếp tục kiểm tra ở vị trí mới

        }

    }
    // Đổi chỗ 2 phần tử trong mảng heap và cập nhật lại vị trí mới của cả 2 trong indexById
    private void swap(int i, int j){
        Entry<T> entryI = heap.get(i);
        Entry<T> entryJ = heap.get(j);
        heap.set(i, entryJ);
        heap.set(j, entryI);
        indexById.put(entryI.id, j);// entryJ giờ nằm ở i
        indexById.put(entryJ.id, i);// entryI giờ nằm ở j
    }
    // Hàm phụ trợ so sánh giá trị tại 2 vị trí i và j dựa trên comparator
    private int compare(int i, int j){
        return comparator.compare(heap.get(i).value, heap.get(j).value);
    }
}
