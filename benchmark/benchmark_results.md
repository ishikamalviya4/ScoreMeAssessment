| n | K | density | seed | Feasible | Penalty | Runtime (ms) | Violation Reason |
|---|---|---------|------|----------|---------|--------------|------------------|
| 8 | 3 | 0.3 | 1 | True | 41.46 | 381 | None |
| 10 | 4 | 0.4 | 2 | True | 93.98 | 278 | None |
| 12 | 4 | 0.5 | 3 | False | 2000106.64 | 369 | Conflict between T3 and T6 |
| 50 | 8 | 0.25 | 10 | False | 1001005.02 | 857 | Conflict between T27 and T48 |
| 100 | 10 | 0.3 | 11 | False | 60002932.57 | 2441 | Conflict between T0 and T61 |
| 150 | 12 | 0.35 | 12 | False | 113005018.25 | 5232 | Conflict between T0 and T67 |
| 200 | 15 | 0.4 | 20 | False | 256009347.41 | 9117 | Conflict between T1 and T35 |
| 200 | 5 | 0.6 | 21 | False | 1975002097.29 | 16805 | Conflict between T0 and T7 |
| 200 | 20 | 0.1 | 22 | True | 9748.18 | 3207 | None |


Explanation of Failures:

The infeasible cases mostly occur when the conflict density is high or the number of slots (K) is too small.

For instance when n=200, K=5, density=0.6, most tasks are conflicting with each other. So it would take lots of slots to separate these tasks. But we only have 5 slots totally, so there is no way we can assign all these tasks without conflict.

Similarly, tight SLA windows and limited capacity further restrict possible assignments.

The algorithm correctly identifies these cases as infeasible instead of producing invalid assignments.