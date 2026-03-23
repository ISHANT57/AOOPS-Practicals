package Lab4_202410101200059.segment_tree;

import java.util.*;
import java.util.function.UnaryOperator;

public class GenericRangeST<T extends Number> {

    List<T> data;
    List<T> stArray;
    int paddedSize;
    java.util.function.BinaryOperator<T> mergefn;
    T identity;

    public GenericRangeST(List<T> data, java.util.function.BinaryOperator<T> mergefn, T identity){
        this.data = new ArrayList<>(data);
        this.mergefn = mergefn;
        this.identity = identity;
        this.paddedSize = getNextPowerOfTwo(data.size());

        this.stArray = new ArrayList<>(Collections.nCopies(2 * paddedSize, identity));

        build(1);
    }

    public int getNextPowerOfTwo(int size) {
        int n = 1;
        while (n < size) n *= 2;
        return n;
    }

    public void build(int ind) {
        if (ind >= paddedSize) {
            int dataIndex = ind - paddedSize;
            if (dataIndex < data.size()) {
                stArray.set(ind, data.get(dataIndex));
            } else {
                stArray.set(ind, identity);
            }
            return;
        }

        build(2 * ind);
        build(2 * ind + 1);

        stArray.set(ind, mergefn.apply(
                stArray.get(2 * ind),
                stArray.get(2 * ind + 1)
        ));
    }

    // ✅ FIXED UPDATE
    public void update(int dataIndex, T newValue) {
        if (dataIndex < 0 || dataIndex >= data.size()) return;

        int treeIndex = dataIndex + paddedSize;

        stArray.set(treeIndex, newValue);
        data.set(dataIndex, newValue);

        int i = treeIndex / 2;
        while (i >= 1) {
            stArray.set(i, mergefn.apply(
                    stArray.get(2 * i),
                    stArray.get(2 * i + 1)
            ));
            i /= 2;
        }
    }

    private T queryHelper(int node, int low, int high, int l, int r) {
        if (r < low || l > high) return identity;

        if (l <= low && high <= r) return stArray.get(node);

        int mid = (low + high) / 2;

        T left = queryHelper(2 * node, low, mid, l, r);
        T right = queryHelper(2 * node + 1, mid + 1, high, l, r);

        return mergefn.apply(left, right);
    }

    public T query(int l, int r) {
        return queryHelper(1, 0, paddedSize - 1, l, r);
    }


    // public  void update2 (int idx,UnaryOperator<T> updateFn){
    //     if (idx < 0 || idx >= data.size()) return;

    //     int treeIndex = idx + paddedSize;

    //     stArray.set(treeIndex, updateFn.apply(stArray.get(treeIndex)));
    //     data.set(idx, stArray.get(treeIndex));

    //     int i = treeIndex / 2;
    //     while (i >= 1) {
    //         stArray.set(i, mergefn.apply(
    //                 stArray.get(2 * i),
    //                 stArray.get(2 * i + 1)
    //         ));
    //         i /= 2;
    //     }
       
    // }

    public void update2(int idx, UnaryOperator<T> updateFn) {
    if (idx < 0 || idx >= data.size()) return;

    // 🔥 Step 1: get old value
    T oldValue = data.get(idx);

    // 🔥 Step 2: apply function
    T newValue = updateFn.apply(oldValue);

    // 🔥 Step 3: reuse update()
    update(idx, newValue);
        }
}