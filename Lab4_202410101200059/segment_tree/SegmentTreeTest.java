public class SegmentTreeTest {
    public static void main(String[] args) {

        int[] arr = {1, 3, 5, 7, 9, 11};

        SegmentTree_Array st = new SegmentTree_Array(arr);

        // 🔹 Query
        System.out.println("Sum of range (1, 3): " + st.query(1, 3));
        // Expected: 3 + 5 + 7 = 15

        // 🔹 Update
        st.update(2, 10); // index 2 → 5 becomes 10

        // 🔹 Query again
        System.out.println("After update:");
        System.out.println("Sum of range (1, 3): " + st.query(1, 3));
        // Expected: 3 + 10 + 7 = 20
    }
}