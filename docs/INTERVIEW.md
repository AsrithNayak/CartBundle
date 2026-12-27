# Interview preparation

**1. Why must prices be sorted?**
Sorting tells us which way the sum changes: moving left forward cannot decrease it, moving right backward cannot increase it. Without order, discarding an item could lose a valid pair.

**2. Why can the left pointer move when the sum is too small?**
The right item is the largest remaining. If left + largest is below the target, left cannot reach it with anyone, so it is safe to drop.

**3. How are duplicate prices handled?**
Each product has its own ID and position. `left < right` ensures two different positions, so two Rs 50 items can make Rs 100 but one cannot be used twice.

**Exercise (target 1500; 100, 300, 500, 700, 800, 900)**
100+900=1000, move left. 300+900=1200, move left. 500+900=1400, move left.
700+900=1600, move right. 700+800=1500, match: (P4, P5).

**Likely follow-ups**
- *Is the whole solution O(N)?* No. Only the search is; with sorting it is O(N log N).
- *Why not a hash map?* It finds a pair in O(N) average time without sorting, but uses O(N) extra memory.
- *Sorting memory?* Java's object sort can use O(N); the O(1) claim is for the search only.
- *Why integer prices?* Floating-point sums may fail exact equality. Store paise as integers if needed.
