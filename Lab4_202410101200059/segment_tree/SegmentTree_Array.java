public class SegmentTree_Array {
    int[] tree;
    int n;

    public SegmentTree_Array(int[] nums) {
        n = nums.length;
        tree = new int[4 * n];
        build(nums, 0, 0, n - 1);
    }

    private void build(int[] nums, int index, int left, int right) {
        if (left == right) {
            tree[index] = nums[left];
            return;
        }

        int mid = (left + right) / 2;
        build(nums, 2 * index + 1, left, mid);
        build(nums, 2 * index + 2, mid + 1, right);

        tree[index] = tree[2 * index + 1] + tree[2 * index + 2];
    }

    public int query(int ql, int qr) {
        return queryUtil(0, 0, n - 1, ql, qr);
    }

    private int queryUtil(int index, int left, int right, int ql, int qr) {
        // No overlap
        if (qr < left || ql > right) return 0;

        // Complete overlap
        if (ql <= left && right <= qr) return tree[index];

        int mid = (left + right) / 2;
        int leftSum = queryUtil(2 * index + 1, left, mid, ql, qr);
        int rightSum = queryUtil(2 * index + 2, mid + 1, right, ql, qr);

        return leftSum + rightSum;
    }

    public void update(int pos, int val) {
        updateUtil(0, 0, n - 1, pos, val);
    }

    private void updateUtil(int index, int left, int right, int pos, int val) {
        if (left == right) {
            tree[index] = val;
            return;
        }

        int mid = (left + right) / 2;
        if (pos <= mid) {
            updateUtil(2 * index + 1, left, mid, pos, val);
        } else {
            updateUtil(2 * index + 2, mid + 1, right, pos, val);
        }

        tree[index] = tree[2 * index + 1] + tree[2 * index + 2];
    }
}