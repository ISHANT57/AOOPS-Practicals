package Lab4_202410101200059.segment_tree;

import java.util.Arrays;
import java.util.List;

public class TestGenericRangeST {

    public static void main(String[] args) {

        List<Integer> data = Arrays.asList(1, 3, 5, 7, 9, 11);

        // SUM
        GenericRangeST<Integer> sumST = new GenericRangeST<>(data, (a,b)->a+b, 0);

        // PRODUCT
        GenericRangeST<Integer> productST = new GenericRangeST<>(data, (a,b)->a*b, 1);

        // MIN
        GenericRangeST<Integer> minST = new GenericRangeST<>(data, Math::min, Integer.MAX_VALUE);

        // MAX
        GenericRangeST<Integer> maxST = new GenericRangeST<>(data, Math::max, Integer.MIN_VALUE);

        // GCD
        GenericRangeST<Integer> gcdST = new GenericRangeST<>(data, TestGenericRangeST::gcd, 0);

        System.out.println("=== SUM === " + sumST.query(0,5));
        System.out.println("=== PRODUCT === " + productST.query(0,5));
        System.out.println("=== MIN === " + minST.query(0,5));
        System.out.println("=== MAX === " + maxST.query(0,5));
        System.out.println("=== GCD === " + gcdST.query(0,5));

        // 🔥 UPDATE TEST
        sumST.update(2, 10);  // 5 → 10
        System.out.println("After Update SUM: " + sumST.query(0,5));


        // 🔥 UPDATE2 TEST
        sumST.update2(2, x -> x * 2);  // 10 → 20
        System.out.println("After Update2 SUM: " + sumST.query(0,5));
        System.out.println(data);
    }

    // GCD FUNCTION
    public static int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }
}