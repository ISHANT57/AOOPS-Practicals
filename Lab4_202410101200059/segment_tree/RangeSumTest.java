import java.util.ArrayList;
import java.util.List;

public class RangeSumTest {
    public static void main(String[] args) {

        List<Integer> list = new ArrayList<>(List.of(2, 1, 5, 3));
        RangeSumST st = new RangeSumST(list);

        System.out.println("Query (0,3): " + st.query(0, 3)); // 11
        System.out.println("Query (1,2): " + st.query(1, 2)); // 6

        st.update(1, 10);

        System.out.println("After update:");
        System.out.println("Query (0,3): " + st.query(0, 3)); // 20
        System.out.println("Query (1,2): " + st.query(1, 2)); // 15
    
}

}
