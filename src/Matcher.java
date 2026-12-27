import java.util.Arrays;
import java.util.Comparator;

/** Finds two distinct products whose prices add up to a voucher target. */
public final class Matcher {
    public record Product(String id, int price) {}

    /** left and right are positions in the sorted list, or -1 if there is no pair. */
    public record Result(int left, int right, long comparisons) {
        public boolean found() { return left >= 0; }
    }

    /** Sorted by price, ties broken by ID, so output is deterministic. */
    public static Product[] sort(Product[] products) {
        Product[] copy = products.clone();
        Arrays.sort(copy, Comparator.comparingInt(Product::price).thenComparing(Product::id));
        return copy;
    }

    public static int[] prices(Product[] products) {
        return Arrays.stream(products).mapToInt(Product::price).toArray();
    }

    /** Checks every pair. O(N^2) time, O(1) extra space. */
    public static Result naive(int[] prices, int target) {
        long comparisons = 0;
        for (int i = 0; i < prices.length - 1; i++) {
            for (int j = i + 1; j < prices.length; j++) { // j > i: never itself
                comparisons++;
                if (prices[i] + prices[j] == target) return new Result(i, j, comparisons);
            }
        }
        return new Result(-1, -1, comparisons);
    }

    /** Prices must be sorted. O(N) time, O(1) extra space. */
    public static Result twoPointer(int[] prices, int target) {
        int left = 0, right = prices.length - 1;
        long comparisons = 0;
        while (left < right) { // strict '<' keeps the two products distinct
            comparisons++;
            int sum = prices[left] + prices[right];
            if (sum == target) return new Result(left, right, comparisons);
            if (sum < target) left++;
            else right--;
        }
        return new Result(-1, -1, comparisons);
    }
}
