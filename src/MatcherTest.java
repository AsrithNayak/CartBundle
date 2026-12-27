import java.util.Arrays;
import java.util.Random;

/** Dependency-free tests. */
public class MatcherTest {
    static void expect(int[] prices, int target, int left, int right) {
        var r = Matcher.twoPointer(prices, target);
        if (r.left() != left || r.right() != right)
            throw new AssertionError(Arrays.toString(prices) + " target " + target + " gave " + r);
    }

    public static void main(String[] args) {
        expect(new int[] {100, 200, 300, 400, 600, 800}, 1000, 1, 5); // example 1
        expect(new int[] {20, 30, 40, 60}, 100, 2, 3);                // example 2
        expect(new int[] {100, 300, 500, 700, 800, 900}, 1500, 3, 4); // exercise
        expect(new int[] {20, 50, 90}, 100, -1, -1);                  // no self-pairing
        expect(new int[] {50, 50}, 100, 0, 1);                        // duplicate prices
        expect(new int[] {}, 100, -1, -1);
        expect(new int[] {100}, 100, -1, -1);
        var rng = new Random(1);
        for (int t = 0; t < 2000; t++) {
            int[] p = rng.ints(rng.nextInt(16), 10, 61).sorted().toArray();
            int target = 20 + rng.nextInt(101);
            var a = Matcher.naive(p, target);
            var b = Matcher.twoPointer(p, target);
            if (a.found() != b.found()) throw new AssertionError("disagree: " + Arrays.toString(p));
            for (var r : new Matcher.Result[] {a, b})
                if (r.found() && (r.left() == r.right() || p[r.left()] + p[r.right()] != target))
                    throw new AssertionError("bad pair: " + r);
        }
        System.out.println("All tests passed.");
    }
}
