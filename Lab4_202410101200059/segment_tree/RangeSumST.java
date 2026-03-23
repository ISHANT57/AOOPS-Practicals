import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RangeSumST {
List<Integer> data;
List<Integer> stArray;
int paddedSize;

public RangeSumST(List<Integer> data){
this.data = data;
this.paddedSize = getNextPowerOfTwo(data);
// System.out.println(this.paddedSize);
this.stArray = new ArrayList<Integer>(Collections.nCopies(2*paddedSize, 0));
System.out.println(this.stArray);
build(1);
System.out.println(this.data);
System.out.println(this.stArray);
}

public int getNextPowerOfTwo(List<Integer> data) {
int size = data.size();
int n = 1;
while (n < size) {
n = n * 2;
}
return n;
}

public void build(int ind) {
if (ind >= this.paddedSize) {
int dataIndex = ind - this.paddedSize;
       if (dataIndex < this.data.size()) {
           this.stArray.set(ind, this.data.get(dataIndex));
       }
       return;
}
build(2*ind);
build((2*ind) + 1);
this.stArray.set(ind, this.stArray.get(2*ind) + this.stArray.get((2*ind) + 1));
}

public void update(int dataIndex, int newValue) {
   if (dataIndex < 0 || dataIndex >= this.data.size()) {
       return;
   }
   int treeIndex = dataIndex + this.paddedSize;
   int oldValue = this.stArray.get(treeIndex);
   int delta = newValue - oldValue;

   this.data.set(dataIndex, newValue);

   int i = treeIndex;
   while (i >= 1) {
       int currentSum = this.stArray.get(i);
       this.stArray.set(i, currentSum + delta);
       i = i / 2;
   }
}

private int queryHelper(int node, int low, int high, int l, int r) {
   if (r < low || l > high) {
       return 0;
   }

   if (low >= l && high <= r) {
       return this.stArray.get(node);
   }

   int mid = low + (high - low) / 2;
   int left = queryHelper(2 * node, low, mid, l, r);
   int right = queryHelper(2 * node + 1, mid + 1, high, l, r);

   return left + right;
}
public int query(int l, int r) {
return queryHelper(1, 0, this.paddedSize - 1, l, r);
}
}