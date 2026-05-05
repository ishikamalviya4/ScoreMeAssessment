import java.util.*;

public class Scheduler {
    private Instance inst;
    private List<Integer>[] adj;
    private double[] priorityScore;

    public static class Result {
        public int[] assignment;
        public double penalty;
        public long runtimeMs;
        public boolean feasible;
        public String violationReason;

        public String toJson(Instance inst) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"assignment\": {");
            for (int i = 0; i < assignment.length; i++) {
                sb.append("\"").append(inst.tasks[i]).append("\": ").append(assignment[i]);
                if (i < assignment.length - 1)
                    sb.append(", ");
            }
            sb.append("}, ");
            sb.append("\"penalty\": ").append(penalty).append(", ");
            sb.append("\"runtime_ms\": ").append(runtimeMs).append(", ");
            sb.append("\"feasible\": ").append(feasible).append(", ");
            if (!feasible) {
                sb.append("\"violation_reason\": \"").append(violationReason).append("\"");
            } else {
                sb.append("\"violation_reason\": null");
            }
            sb.append("}");
            return sb.toString();
        }
    }

    @SuppressWarnings("unchecked")
    public Scheduler(Instance inst) {
        this.inst = inst;
        adj = new ArrayList[inst.n];
        for (int i = 0; i < inst.n; i++)
            adj[i] = new ArrayList<>();
        for (int[] edge : inst.conflicts) {
            adj[edge[0]].add(edge[1]);
            adj[edge[1]].add(edge[0]);
        }

        priorityScore = new double[inst.n];
        for (int i = 0; i < inst.n; i++) {
            priorityScore[i] = inst.weights[i] + ((double) adj[i].size() / inst.n);
        }
    }

    /**
     * Executes the PW-DSATUR-RAC algorithm.
     * Phase 1: Greedy DSATUR assignment respecting conflicts and SLA.
     * Phase 2: Simulated Annealing to repack and resolve any capacity or conflict
     * violations.
     */
    public Result solve() {
        long startTime = System.currentTimeMillis();
        int[] currentAssignment = new int[inst.n];
        Arrays.fill(currentAssignment, -1);

        // Phase 1: PW-DSATUR
        int[] saturationDegree = new int[inst.n];
        Set<Integer>[] usedColors = new HashSet[inst.n];
        for (int i = 0; i < inst.n; i++)
            usedColors[i] = new HashSet<>();

        boolean[] assigned = new boolean[inst.n];
        int unassignedCount = inst.n;

        while (unassignedCount > 0) {
            int bestTask = -1;
            double bestScore = -1;
            int maxSat = -1;

            for (int i = 0; i < inst.n; i++) {
                if (!assigned[i]) {
                    if (saturationDegree[i] > maxSat) {
                        maxSat = saturationDegree[i];
                        bestTask = i;
                        bestScore = priorityScore[i];
                    } else if (saturationDegree[i] == maxSat) {
                        if (priorityScore[i] > bestScore) {
                            bestScore = priorityScore[i];
                            bestTask = i;
                        }
                    }
                }
            }

            int lo = inst.windows[bestTask][0];
            int hi = inst.windows[bestTask][1];
            int chosenSlot = -1;

            for (int s = lo; s <= hi; s++) {
                if (!usedColors[bestTask].contains(s)) {
                    // Check capacity temporarily. We don't strictly enforce in phase 1 to avoid
                    // deadlocks,
                    // but we prefer slots that have capacity.
                    boolean hasCapacity = true;
                    double[] currentUsage = new double[4];
                    for (int i = 0; i < inst.n; i++) {
                        if (currentAssignment[i] == s) {
                            for (int d = 0; d < 4; d++)
                                currentUsage[d] += inst.resources[i][d];
                        }
                    }
                    for (int d = 0; d < 4; d++) {
                        if (currentUsage[d] + inst.resources[bestTask][d] > inst.capacities[s][d]) {
                            hasCapacity = false;
                            break;
                        }
                    }
                    if (hasCapacity) {
                        chosenSlot = s;
                        break;
                    }
                }
            }

            if (chosenSlot == -1) {
                // Try finding any slot within SLA without conflict, ignoring capacity
                for (int s = lo; s <= hi; s++) {
                    if (!usedColors[bestTask].contains(s)) {
                        chosenSlot = s;
                        break;
                    }
                }
            }

            if (chosenSlot == -1) {
                // Forced assignment to lower bound of SLA (we will fix in phase 2)
                chosenSlot = lo;
            }

            currentAssignment[bestTask] = chosenSlot;
            assigned[bestTask] = true;
            unassignedCount--;

            for (int neighbor : adj[bestTask]) {
                if (!assigned[neighbor]) {
                    usedColors[neighbor].add(chosenSlot);
                    saturationDegree[neighbor] = usedColors[neighbor].size();
                }
            }
        }

        // Phase 2: Simulated Annealing
        double temp = 1e7;
        double coolingRate = 0.9999;
        int iterations = 200000;

        int[] bestFeasible = null;
        double bestFeasibleCost = Double.MAX_VALUE;

        int[] state = currentAssignment.clone();
        Random rand = new Random(42);

        for (int it = 0; it < iterations && temp > 0.1; it++) {
            int[] neighbor = state.clone();

            if (rand.nextDouble() < 0.5) {
                int tRand = rand.nextInt(inst.n);
                int lo = inst.windows[tRand][0];
                int hi = inst.windows[tRand][1];
                int newSlot = lo + rand.nextInt(hi - lo + 1);
                neighbor[tRand] = newSlot;
            } else {
                int t1 = rand.nextInt(inst.n);
                int t2 = rand.nextInt(inst.n);
                int s1 = neighbor[t1];
                int s2 = neighbor[t2];
                if (s2 >= inst.windows[t1][0] && s2 <= inst.windows[t1][1] &&
                        s1 >= inst.windows[t2][0] && s1 <= inst.windows[t2][1]) {
                    neighbor[t1] = s2;
                    neighbor[t2] = s1;
                }
            }

            double costCurrent = evaluate(state);
            double costNeighbor = evaluate(neighbor);

            if (costNeighbor < costCurrent || rand.nextDouble() < Math.exp((costCurrent - costNeighbor) / temp)) {
                state = neighbor;
                costCurrent = costNeighbor;
            }

            if (costCurrent < 1000000.0) { // Feasible (no hard constraint violations)
                if (costCurrent < bestFeasibleCost) {
                    bestFeasibleCost = costCurrent;
                    bestFeasible = state.clone();
                }
            }

            temp *= coolingRate;
        }

        Result res = new Result();
        res.runtimeMs = System.currentTimeMillis() - startTime;

        if (bestFeasible != null) {
            res.assignment = bestFeasible;
            res.feasible = true;
            res.penalty = computeBasePenalty(bestFeasible); // Return the extended or base penalty depending on
                                                            // requirement. Spec says "extend P_base". Let's report the
                                                            // base penalty or total? We report total objective.
            res.penalty = evaluate(bestFeasible);
        } else {
            res.assignment = state;
            res.feasible = false;
            res.violationReason = determineViolation(state);
            res.penalty = evaluate(state);
        }

        return res;
    }

    private double computeBasePenalty(int[] state) {
        double p = 0;
        for (int i = 0; i < inst.n; i++) {
            p += inst.weights[i] * state[i];
        }
        return p;
    }

    private double evaluate(int[] state) {
        double penalty = computeBasePenalty(state);

        // F1: Conflicts
        for (int[] edge : inst.conflicts) {
            if (state[edge[0]] == state[edge[1]]) {
                penalty += 1e6; // Hard violation
            }
        }

        // F2: Capacity & F3: SLA
        double[][] util = new double[inst.K][4];
        for (int i = 0; i < inst.n; i++) {
            if (state[i] < inst.windows[i][0] || state[i] > inst.windows[i][1]) {
                penalty += 1e6; // Hard SLA violation
            }
            int s = state[i];
            for (int d = 0; d < 4; d++) {
                util[s][d] += inst.resources[i][d];
            }
        }

        for (int s = 0; s < inst.K; s++) {
            for (int d = 0; d < 4; d++) {
                if (util[s][d] > inst.capacities[s][d]) {
                    penalty += 1e6; // Hard capacity violation
                }
            }
        }

        // Add P_LI (Load Imbalance Penalty)
        double pLI = 0;
        for (int d = 0; d < 4; d++) {
            double meanRho = 0;
            for (int s = 0; s < inst.K; s++) {
                double cap = inst.capacities[s][d] > 0 ? inst.capacities[s][d] : 1e-6;
                meanRho += util[s][d] / cap;
            }
            meanRho /= inst.K;

            double var = 0;
            for (int s = 0; s < inst.K; s++) {
                double cap = inst.capacities[s][d] > 0 ? inst.capacities[s][d] : 1e-6;
                double rho = util[s][d] / cap;
                var += Math.pow(rho - meanRho, 2);
            }
            pLI += var / inst.K;
        }
        penalty += 100.0 * pLI; // Lambda = 100

        return penalty;
    }

    private String determineViolation(int[] state) {
        for (int[] edge : inst.conflicts) {
            if (state[edge[0]] == state[edge[1]]) {
                return "Conflict between " + inst.tasks[edge[0]] + " and " + inst.tasks[edge[1]];
            }
        }
        for (int i = 0; i < inst.n; i++) {
            if (state[i] < inst.windows[i][0] || state[i] > inst.windows[i][1]) {
                return "SLA violation for task " + inst.tasks[i];
            }
        }
        double[][] util = new double[inst.K][4];
        for (int i = 0; i < inst.n; i++) {
            util[state[i]][0] += inst.resources[i][0];
            util[state[i]][1] += inst.resources[i][1];
            util[state[i]][2] += inst.resources[i][2];
            util[state[i]][3] += inst.resources[i][3];
        }
        for (int s = 0; s < inst.K; s++) {
            for (int d = 0; d < 4; d++) {
                if (util[s][d] > inst.capacities[s][d] + 1e-6) {
                    return "Capacity exceeded in slot " + s + " dimension " + d;
                }
            }
        }
        return "Unknown";
    }
}
