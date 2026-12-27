import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.function.BiFunction;

/**
 * Usage: java Benchmark [N ...]   (default: all five sizes)
 * Writes results/benchmark.csv. Large N with the naive method takes minutes.
 */
public class Benchmark {
    static final int RUNS = 5;

    public static void main(String[] args) throws Exception {
        int[] sizes = args.length == 0 ? new int[] {1_000, 10_000, 50_000, 100_000, 500_000}
                : java.util.Arrays.stream(args).mapToInt(Integer::parseInt).toArray();
        Path csv = Path.of("results", "benchmark.csv");
        Files.createDirectories(csv.getParent());
        boolean header = !Files.exists(csv);
        try (var out = new PrintWriter(new FileWriter(csv.toFile(), true), true)) {
            if (header) out.println("N,case,method,time_ms,comparisons,allocated_MB,found,agrees");
            warmUp();
            for (int n : sizes) {
                var rng = new Random(n);
                var products = new Matcher.Product[n];
                // Even prices from 10 to 10,000, so an odd target can never match.
                for (int i = 0; i < n; i++)
                    products[i] = new Matcher.Product(String.format("SKU%06d", i), 10 + 2 * rng.nextInt(4996));
                int a = rng.nextInt(n), b = (a + 1 + rng.nextInt(n - 1)) % n; // distinct
                int valid = products[a].price() + products[b].price();
                int[] prices = Matcher.prices(Matcher.sort(products));
                for (int target : new int[] {valid, 10_001}) {
                    String name = target == valid ? "valid" : "no_pair";
                    boolean fast = run(out, n, name, "two_pointer", Matcher::twoPointer, prices, target, null);
                    run(out, n, name, "naive", Matcher::naive, prices, target, fast);
                    System.out.println("done N=" + n + " " + name);
                }
            }
        }
    }

    static boolean run(PrintWriter out, int n, String name, String method,
                       BiFunction<int[], Integer, Matcher.Result> f, int[] prices, int target, Boolean other) {
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long thread = Thread.currentThread().threadId();
        Integer boxed = target; // box once so it is not counted as search memory
        Matcher.Result r = null;
        long nanos = 0, bytes = 0;
        for (int i = 0; i < RUNS; i++) {
            long before = bean.getThreadAllocatedBytes(thread);
            long start = System.nanoTime();
            r = f.apply(prices, boxed);
            nanos += System.nanoTime() - start;
            bytes = Math.max(bytes, bean.getThreadAllocatedBytes(thread) - before);
        }
        if (other != null && other != r.found()) throw new AssertionError("implementations disagree");
        out.println(n + "," + name + "," + method + "," + nanos / 1e6 / RUNS + "," + r.comparisons()
                + "," + bytes / 1048576.0 + "," + r.found() + "," + (other == null ? "" : "true"));
        return r.found();
    }

    /** Lets the JIT compile both methods before anything is timed. */
    static void warmUp() {
        int[] p = new Random(0).ints(2000, 10, 10_000).sorted().toArray();
        for (int i = 0; i < 300; i++) {
            Matcher.naive(p, 30_000);
            for (int j = 0; j < 100; j++) Matcher.twoPointer(p, 30_000);
        }
    }
}
