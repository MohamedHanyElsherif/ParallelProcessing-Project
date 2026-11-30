# Parallel Processing Project — Merge Sort

A Java project that implements and compares **Sequential Merge Sort**, **Parallel Merge Sort**, and Java's built-in `Arrays.sort()`. The parallel implementation uses Java's **Fork/Join Framework** to divide sorting work across tasks.

## Project objectives

- Implement Merge Sort sequentially.
- Implement a parallel version using `ForkJoinPool` and `RecursiveAction`.
- Validate both implementations against Java's `Arrays.sort()`.
- Benchmark the implementations on different input sizes and patterns.

## Requirements

- JDK 8 or later.
- No external libraries are required.

## Project structure

```text
.
├── Main.java                  # Interactive sorting demonstration
├── SortAlgorithm.java         # Shared sorting interface
├── SequentialMergeSort.java   # Sequential Merge Sort implementation
├── ParallelMergeSort.java     # Fork/Join parallel implementation
├── TestValidation.java        # Correctness tests for both algorithms
├── SortBenchmark.java         # Benchmark utilities
├── BenchmarkMain.java         # Benchmark application entry point
├── docs/
│   ├── README.md              # Documentation index
│   └── CONTRIBUTING.md        # Team integration guide
└── README.md
```

All Java files use the default package. Compile commands should be run from the project root.

## Build

Install a JDK, open a terminal in the project folder, and compile:

```bash
javac *.java
```

## Run the sorting demonstration

```bash
java Main
```

Enter the array size and its integer values. Then choose **1** for Sequential Merge Sort or **2** for Parallel Merge Sort. When choosing the parallel version, enter a positive threshold. The threshold controls when a task switches to sequential sorting.

## Run correctness tests

```bash
java TestValidation
```

Both algorithms are checked against `Arrays.sort()` using empty and single-element arrays, sorted and reverse-sorted data, random values, duplicates, negative values, integer boundary values, and a larger random array. The program reports passed and failed cases and exits with an error if any test fails.

## Run performance benchmarks

```bash
java BenchmarkMain
```

The benchmark compares Sequential Merge Sort, Parallel Merge Sort, and Java's `Arrays.sort()` for array sizes **1,000**, **10,000**, and **100,000**, using random and reverse-sorted inputs. Each measurement uses warm-up iterations followed by repeated runs and reports the average time in milliseconds.

### Benchmark notes

- The parallel threshold controls the smallest sub-array handled by a sequential task. The default benchmark uses `new ParallelMergeSort(4)`.
- Results depend on the CPU, JDK, available processors, system load, and threshold. Run benchmarks several times and do not treat one run as a universal result.
- This is an educational benchmark, not a full statistical microbenchmark. Array copying is outside the timed sorting section; Fork/Join pool creation is included in each parallel sort call.

## Design overview

### Shared interface

`SortAlgorithm` defines one method:

```java
void sort(int[] array);
```

Both sorting implementations follow this contract, allowing the benchmark and validation programs to use either algorithm interchangeably.

### Sequential Merge Sort

`SequentialMergeSort` recursively divides the array into two halves, sorts each half, and merges the sorted halves. It sorts the supplied array in place.

- Time complexity: **O(n log n)**.
- Auxiliary space: **O(n)** for temporary merge arrays.
- Stable: **Yes**; equal values retain their relative order.

### Parallel Merge Sort

`ParallelMergeSort` uses a `ForkJoinPool` and a recursive `RecursiveAction`. Each task splits its range into left and right tasks. One task is forked while the other runs on the current worker; the first task is joined before the two sorted ranges are merged.

When a range is no larger than the configured threshold, it is sorted sequentially.

- Uses Java's Fork/Join work-stealing framework.
- Child tasks operate on disjoint array ranges.
- The pool is shut down after the sorting operation completes.

## Team integration

The project is divided into small classes around the shared `SortAlgorithm` interface:

| Component | Responsibility | Integration contract |
| --- | --- | --- |
| `SortAlgorithm.java` | Shared interface | Keep `void sort(int[] array)` unchanged. |
| `SequentialMergeSort.java` | Sequential implementation | Implements the interface and exposes the merge helper used by the parallel algorithm. |
| `ParallelMergeSort.java` | Parallel implementation | Implements the interface; constructor accepts a positive threshold. |
| `TestValidation.java` | Correctness checks | Compare each result with `Arrays.sort()`. |
| `SortBenchmark.java` | Performance measurement | Accept implementations through the shared interface. |
| `Main.java` | Interactive demonstration | Allows the user to select either algorithm. |
| `BenchmarkMain.java` | Benchmark entry point | Runs the comparison with the default configuration. |

### Integration checklist

1. Agree on the shared interface before implementing separate components.
2. Keep class names, method signatures, and constructor parameters consistent.
3. Keep all source files in the default package unless the team updates every file and import together.
4. Compile all Java files from the project root.
5. Run `java TestValidation` after merging changes.
6. Run benchmarks only after correctness tests pass.

See [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md) for the suggested team workflow and review checklist.

## Current implementation notes

- Parallel sorting creates a Fork/Join pool for each call to `sort`. Reusing a pool could be explored as a future optimization.
- Parallel sorting can be slower for small arrays because task scheduling and pool-management overhead may outweigh the parallel work.
- The benchmark is intended to compare the approaches for coursework; it should not be treated as a rigorous JVM microbenchmark.

## Troubleshooting

**`javac` or `java` is not recognized**  
Install a JDK and configure your system `PATH`, or invoke the executables using their full paths.

**`error: file not found: *.java`**  
Run the command from the folder containing the source files.

**The parallel version is slower**  
Try larger arrays and experiment with the threshold. Parallel overhead is usually more visible for smaller inputs.

## License

No license has been specified in this repository. Ask the repository owner before reusing or redistributing this code outside the intended project context.
