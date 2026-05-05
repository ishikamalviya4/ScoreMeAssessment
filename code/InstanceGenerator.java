import java.util.Random;

public class InstanceGenerator {

    public static Instance generate(int n, int K, double conflictDensity, long seed) {
        Instance inst = new Instance(n, K);
        Random random = new Random(seed);

        for (int i = 0; i < n; i++) {
            inst.tasks[i] = "T" + i;
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (random.nextDouble() < conflictDensity) {
                    inst.conflicts.add(new int[]{i, j});
                }
            }
        }

        double[] cap = {32.0, 128.0, 8.0, 6.0};
        int denom = (n / K) + 1;

        for (int i = 0; i < n; i++) {
            for (int d = 0; d < 4; d++) {
                double upperBound = Math.floor(cap[d] / denom);
                // random.uniform(1, upperBound)
                inst.resources[i][d] = 1.0 + (upperBound - 1.0) * random.nextDouble();
            }
        }

        for (int i = 0; i < K; i++) {
            inst.capacities[i] = cap.clone();
        }

        for (int i = 0; i < n; i++) {
            int maxLo = K - 2;
            int lo = maxLo >= 0 ? random.nextInt(maxLo + 1) : 0;
            int maxHi = K - 1;
            int hi = lo + 1 + random.nextInt(maxHi - lo);
            inst.windows[i][0] = lo;
            inst.windows[i][1] = hi;
        }

        for (int i = 0; i < n; i++) {
            inst.weights[i] = 1.0 + (10.0 - 1.0) * random.nextDouble();
        }

        return inst;
    }
}
