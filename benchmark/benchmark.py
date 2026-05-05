import subprocess
import json
import matplotlib.pyplot as plt

def run_java_benchmark(n, K, density, seed):
    print(f"Running benchmark: n={n}, K={K}, density={density}, seed={seed}")
    cmd = ["java", "-cp", "../code", "Run", "--n", str(n), "--K", str(K), "--density", str(density), "--seed", str(seed)]
    result = subprocess.run(cmd, capture_output=True, text=True)
    if result.returncode != 0:
        print(f"Error running java: {result.stderr}")
        return None
    try:
        return json.loads(result.stdout)
    except json.JSONDecodeError as e:
        print(f"Failed to parse JSON: {result.stdout}")
        return None

benchmarks = [
    {"n": 8, "K": 3, "density": 0.3, "seed": 1},
    {"n": 10, "K": 4, "density": 0.4, "seed": 2},
    {"n": 12, "K": 4, "density": 0.5, "seed": 3},
    {"n": 50, "K": 8, "density": 0.25, "seed": 10},
    {"n": 100, "K": 10, "density": 0.30, "seed": 11},
    {"n": 150, "K": 12, "density": 0.35, "seed": 12},
    {"n": 200, "K": 15, "density": 0.40, "seed": 20},
    {"n": 200, "K": 5, "density": 0.60, "seed": 21},
    {"n": 200, "K": 20, "density": 0.10, "seed": 22}
]

results = []

print("=== Starting Benchmark Suite ===")
for b in benchmarks:
    res = run_java_benchmark(b['n'], b['K'], b['density'], b['seed'])
    if res:
        res.update(b)
        results.append(res)
        print(f"  -> Feasible: {res['feasible']}, Penalty: {res['penalty']:.2f}, Runtime: {res['runtime_ms']}ms")
    else:
        print("  -> Failed to get result")

# Generate Charts
valid_results = [r for r in results if r['feasible']]
n_vals = [r['n'] for r in valid_results]
penalties = [r['penalty'] for r in valid_results]
runtimes = [r['runtime_ms'] for r in valid_results]

# Penalty vs N
plt.figure(figsize=(8, 5))
plt.scatter(n_vals, penalties, color='blue', alpha=0.7)
plt.plot(n_vals, penalties, color='blue', linestyle='--', alpha=0.5)
plt.title('Penalty vs Number of Tasks (n)')
plt.xlabel('Number of Tasks (n)')
plt.ylabel('Penalty Score')
plt.grid(True)
plt.tight_layout()
plt.savefig('penalty_vs_n.png')
print("Saved penalty_vs_n.png")

# Runtime vs N
plt.figure(figsize=(8, 5))
plt.scatter(n_vals, runtimes, color='red', alpha=0.7)
plt.plot(n_vals, runtimes, color='red', linestyle='--', alpha=0.5)
plt.title('Runtime (ms) vs Number of Tasks (n)')
plt.xlabel('Number of Tasks (n)')
plt.ylabel('Runtime (ms)')
plt.grid(True)
plt.tight_layout()
plt.savefig('runtime_vs_n.png')
print("Saved runtime_vs_n.png")

# Write out markdown table of results
with open('benchmark_results.md', 'w') as f:
    f.write("| n | K | density | seed | Feasible | Penalty | Runtime (ms) | Violation Reason |\n")
    f.write("|---|---|---------|------|----------|---------|--------------|------------------|\n")
    for r in results:
        f.write(f"| {r['n']} | {r['K']} | {r['density']} | {r['seed']} | {r['feasible']} | {r['penalty']:.2f} | {r['runtime_ms']} | {r['violation_reason']} |\n")

print("Benchmark suite finished. Results saved to benchmark_results.md.")
