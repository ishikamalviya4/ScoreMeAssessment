import java.util.*;

public class SchedulerTest {
    
    public static void main(String[] args) {
        System.out.println("Running tests...");
        testAllConflictGraph();
        testZeroCapacitySlot();
        testTightSLAWindows();
        testSingleTaskInstance();
        System.out.println("All tests passed!");
    }
    
    private static void testAllConflictGraph() {
        Instance inst = new Instance(4, 3);
        for(int i=0; i<4; i++) {
            inst.tasks[i] = "T" + i;
            inst.weights[i] = 1;
            inst.windows[i] = new int[]{0, 2};
            inst.resources[i] = new double[]{1, 1, 1, 1};
        }
        for(int i=0; i<3; i++) {
            inst.capacities[i] = new double[]{10, 10, 10, 10};
        }
        inst.conflicts.add(new int[]{0, 1});
        inst.conflicts.add(new int[]{0, 2});
        inst.conflicts.add(new int[]{0, 3});
        inst.conflicts.add(new int[]{1, 2});
        inst.conflicts.add(new int[]{1, 3});
        inst.conflicts.add(new int[]{2, 3});
        
        Scheduler s = new Scheduler(inst);
        Scheduler.Result r = s.solve();
        
        if (r.feasible) {
            throw new AssertionError("testAllConflictGraph failed: Should be infeasible since 4 tasks need 4 colors but only 3 slots exist.");
        }
    }
    
    private static void testZeroCapacitySlot() {
        Instance inst = new Instance(2, 2);
        for(int i=0; i<2; i++) {
            inst.tasks[i] = "T" + i;
            inst.weights[i] = 1;
            inst.windows[i] = new int[]{0, 1};
            inst.resources[i] = new double[]{10, 10, 10, 10};
        }
        inst.capacities[0] = new double[]{0, 0, 0, 0}; // slot 0 has 0 cap
        inst.capacities[1] = new double[]{20, 20, 20, 20}; // slot 1 has enough
        
        Scheduler s = new Scheduler(inst);
        Scheduler.Result r = s.solve();
        
        if (!r.feasible) {
            throw new AssertionError("testZeroCapacitySlot failed: Should be feasible by putting both in slot 1.");
        }
        if (r.assignment[0] == 0 || r.assignment[1] == 0) {
            throw new AssertionError("testZeroCapacitySlot failed: Assigned to 0-capacity slot.");
        }
    }
    
    private static void testTightSLAWindows() {
        Instance inst = new Instance(2, 4);
        for(int i=0; i<2; i++) {
            inst.tasks[i] = "T" + i;
            inst.weights[i] = 1;
            inst.resources[i] = new double[]{1, 1, 1, 1};
        }
        for(int i=0; i<4; i++) {
            inst.capacities[i] = new double[]{10, 10, 10, 10};
        }
        inst.windows[0] = new int[]{3, 3}; // T0 must be in slot 3
        inst.windows[1] = new int[]{1, 1}; // T1 must be in slot 1
        
        Scheduler s = new Scheduler(inst);
        Scheduler.Result r = s.solve();
        
        if (!r.feasible) {
            throw new AssertionError("testTightSLAWindows failed: Should be feasible.");
        }
        if (r.assignment[0] != 3 || r.assignment[1] != 1) {
            throw new AssertionError("testTightSLAWindows failed: SLAs not respected.");
        }
    }
    
    private static void testSingleTaskInstance() {
        Instance inst = new Instance(1, 3);
        inst.tasks[0] = "T0";
        inst.weights[0] = 5;
        inst.windows[0] = new int[]{0, 2};
        inst.resources[0] = new double[]{1, 1, 1, 1};
        for(int i=0; i<3; i++) inst.capacities[i] = new double[]{10, 10, 10, 10};
        
        Scheduler s = new Scheduler(inst);
        Scheduler.Result r = s.solve();
        
        if (!r.feasible) {
            throw new AssertionError("testSingleTaskInstance failed: Should be feasible.");
        }
        // with weight 5, it should prefer slot 0 to minimize P_base
        if (r.assignment[0] != 0) {
            throw new AssertionError("testSingleTaskInstance failed: Should assign to earliest slot to minimize base penalty.");
        }
    }
}
