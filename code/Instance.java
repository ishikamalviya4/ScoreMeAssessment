import java.util.*;

public class Instance {
    public int n;
    public int K;
    public String[] tasks;
    public List<int[]> conflicts;
    public double[][] resources;
    public double[][] capacities;
    public int[][] windows;
    public double[] weights;

    public Instance(int n, int K) {
        this.n = n;
        this.K = K;
        this.tasks = new String[n];
        this.conflicts = new ArrayList<>();
        this.resources = new double[n][4];
        this.capacities = new double[K][4];
        this.windows = new int[n][2];
        this.weights = new double[n];
    }
}
