# CartBundle

A checkout voucher matcher in Java: find two **distinct** products whose prices add up to a target amount exactly. It compares nested loops with the Two-Pointer technique.

## Run it (JDK 21)

```bash
javac -d out src/*.java
java -cp out Main          # demo with step-by-step trace
java -cp out MatcherTest   # tests
java -cp out Benchmark     # all sizes, several minutes
java -cp out Graph         # redraw graphs
```

`Benchmark` appends to `results/benchmark.csv`, so delete that file before a fresh run.

## How it works

Prices are sorted, then one pointer starts at each end. If the sum is too small, the left pointer moves forward. If it is too large, the right pointer moves backward. If it matches, the pair is returned.

| | Naive | Two-Pointer |
|---|---|---|
| Search | O(N²) | O(N) |
| Total including sorting | O(N²) | O(N log N) |
| Extra space for search | O(1) | O(1) |

## Results (no-pair case)

All values are measured, averaged over 5 runs, matching time only. Timings vary by machine.

| N | Naive (ms) | Two-Pointer (ms) | Naive comparisons | Two-Pointer comparisons |
|---|---|---|---|---|
| 1,000 | 1.86 | 0.005 | 499,500 | 999 |
| 10,000 | 9.66 | 0.524 | 49,995,000 | 9,999 |
| 50,000 | 252 | 0.178 | 1,249,975,000 | 49,999 |
| 1,00,000 | 966 | 0.355 | 4,999,950,000 | 99,999 |
| 5,00,000 | 29,291 | 0.796 | 124,999,750,000 | 499,999 |

![Time](results/time.png)
![Comparisons](results/comparisons.png)

## Reading the results

- **Valid-pair case:** with many products, a match often appears very early, so naive can be as fast as or faster than two-pointer (see N = 1,000 and 5,00,000 in the CSV). The no-pair case shows the worst-case difference.
- Very small timings are noisy because of Java's JIT compiler. Comparison counts are exact.
- `allocated_MB` is the memory allocated on the thread during a search, used as a measure of auxiliary memory. It is not total heap usage.
- Both methods agree on whether a pair exists. They may return different pairs.
- Test prices are even (₹10 to ₹10,000), so target 10,001 can never match.
