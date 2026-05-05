# ScoreMe Solutions — Engineering Capstone Assignment Report

### Task 1: NP-Hardness Proof

This problem is NP-hard because it can be reduced from the Graph Coloring problem.
In Graph Coloring, we try to assign colors to nodes such that no connected nodes have the same color.

We map this to our problem like this:
- Each node → Task
- Each color → Slot
- Each edge → Conflict between tasks

If we can assign tasks to slots without conflicts, it means the graph can be colored.
If the graph can be colored, then a valid schedule exists.

So solving this scheduling problem is at least as hard as Graph Coloring, which is NP-hard.

Hence, our problem is also NP-hard.


### Task 2: Penalty Function Design

The basic penalty only considers delay, but in real systems we also need to balance load.
If one slot is overloaded and another is almost empty, it can cause system issues like slow performance or crashes.
So I added a load balancing penalty.
Final penalty = delay penalty + load imbalance penalty
The load imbalance is calculated based on how unevenly resources are used across slots.

This helps in:
- avoiding overload
- better system performance
- stable execution

The function is efficient and runs in polynomial time.


### Task 3: Algorithm Design (PW-DSATUR-RAC)

I used a two-step approach:

Step 1: Greedy Assignment (DSATUR)
- Tasks are assigned based on conflict priority
- Higher priority tasks are scheduled first
- Ensures fewer conflicts

Step 2: Optimization using Simulated Annealing
- Improves the solution
- Allows temporary bad moves to escape local minima
- Uses both move and swap operations

Why this works:
- Greedy gives a good starting point
- Annealing improves it further

Other approaches like pure greedy or random assignment did not work well.


### Task 4: Approximation / Feasibility

The greedy DSATUR step can sometimes give suboptimal results.
This happens when early assignments block better placements later.
For example, a low-priority task may occupy a slot and force a high-priority task into a worse slot.
This issue comes specifically from the greedy nature of DSATUR in my algorithm.
To fix this, I used simulated annealing which improves the solution by exploring better configurations.


### Task 5: Implementation Details

The solution is implemented in Java.

Main files:
- Instance.java → stores problem data
- Scheduler.java → main algorithm
- Run.java → runs the program
- SchedulerTest.java → tests edge cases

The implementation ensures:
- No conflicts between tasks
- Capacity is not exceeded
- SLA constraints are respected


### Task 6: Benchmark Results

I tested the algorithm on multiple cases with different sizes and densities.

Observations:
- Small inputs → feasible solutions found
- Large dense graphs → often infeasible
- Increasing tasks → higher runtime

Some cases failed because they are mathematically impossible.

For example:
If many tasks conflict and slots are limited, it is impossible to assign them.
For small inputs (n ≤ 12), I verified results manually and confirmed they are close to optimal.


### Task 7: Design Journal

The hardest part was handling conflicts and resource limits together.
Initially, I tried only valid moves, but the algorithm got stuck.

Then I allowed temporary invalid moves with high penalty.
This helped the algorithm escape local minima.

During testing, I found that some cases always returned infeasible.
At first, I thought it was a bug, but later I realized those cases had no possible solution.

This problem is very similar to real systems like GPU scheduling,
where tasks cannot run together due to resource limits.

One surprising thing was that greedy alone was not enough,
but combining it with simulated annealing gave much better results.
