public class Run {

    public static void main(String[] args) {
        int n = 8;
        int K = 3;
        double density = 0.3;
        long seed = 42;

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--n") && i + 1 < args.length) {
                n = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--K") && i + 1 < args.length) {
                K = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--density") && i + 1 < args.length) {
                density = Double.parseDouble(args[++i]);
            } else if (args[i].equals("--seed") && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            }
        }

        Instance inst = InstanceGenerator.generate(n, K, density, seed);
        Scheduler scheduler = new Scheduler(inst);
        Scheduler.Result result = scheduler.solve();

        System.out.println(result.toJson(inst));
    }
}
