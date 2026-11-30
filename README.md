# Parallel Processing Project — Merge Sort

A Java project comparing **Sequential Merge Sort**, **Parallel Merge Sort**, and Java's built-in `Arrays.sort()`. The parallel implementation uses Java's **Fork/Join Framework** to divide work across tasks.

## Project objectives

- Implement Merge Sort sequentially.
- Implement a parallel version using `ForkJoinPool` and `RecursiveAction`.
- Validate both implementations against Java's `Arrays.sort()`.
- Benchmark the implementations on different input sizes and patterns.

## Requirements

- JDK 8 or later.
- No external libraries are required.

> Use a JDK installation (not only a JRE) so that `javac` is available.

## Project structure

```text
.
├── Main.java                 # Interactive example using sequential sorting
├── SortAlgorithm.java        # Common sorting interface
├── SequentialMergeSort.java  # Recursive sequential Merge Sort
├── ParallelMergeSort.java    # Fork/Join parallel Merge Sort
├── TestValidation.java       # Correctness tests for both algorithms
├── SortBenchmark.java        # Performance benchmark utilities
├── docs/
│   ├── README.md             # Documentation index
│   └── CONTRIBUTING.md       # Team integration guide
└── README.md
```

All Java files currently use the default package, so compile them from the project root.

## Build

Compile all source files:

```bash
javac *.java
```

## Run the interactive example

```bash
java Main
```

Enter the number of elements, followed by the integer values. The current `Main` example uses `SequentialMergeSort`.

## Run correctness validation

```bash
java TestValidation
```

The validation program tests both algorithms with empty and single-element arrays, sorted and reverse-sorted data, random values, duplicates, negative values, and a larger random array. Each result is compared with the output of `Arrays.sort()`.

## Run performance benchmarks

The repository contains the `SortBenchmark` utility. To run it, create a small benchmark entry point:

```java
public class BenchmarkMain {
    public static void main(String[] args) {
        SortAlgorithm sequential = new SequentialMergeSort();
        SortAlgorithm parallel = new ParallelMergeSort(4);

        SortBenchmark.runBenchmarks(sequential, parallel);
    }
}
```

Save this as `BenchmarkMain.java`, then compile and run:

```bash
javac *.java
java BenchmarkMain
```

The current benchmark configuration tests array sizes **1,000**, **10,000**, and **100,000**, using random and reverse-sorted inputs. It performs warm-up iterations and reports the average execution time in milliseconds for each implementation.

### Benchmark notes

- The parallel threshold controls the smallest sub-array handled by a sequential task. For example, `new ParallelMergeSort(4)` switches to sequential sorting when a task contains four or fewer elements.
- Results depend on the CPU, JDK, available processors, system load, and threshold. Run benchmarks several times and avoid treating one run as a universal result.
- This is a simple educational comparison, not a full statistical microbenchmark. Array copying is outside the timed sorting section; Fork/Join pool creation is currently part of each parallel sort call.

## Design overview

### Shared interface

`SortAlgorithm` defines one method:

```java
void sort(int[] array);
```

This allows the benchmark and validation code to work with either implementation without depending on its concrete class.

### Sequential Merge Sort

`SequentialMergeSort` recursively divides the array into two halves, sorts each half, and merges the sorted halves. It sorts the supplied array in place.

- Time complexity: **O(n log n)**.
- Auxiliary space: **O(n)** for the temporary merge arrays.
- Stable: **Yes** (equal values are merged in their original relative order).

### Parallel Merge Sort

`ParallelMergeSort` uses a `ForkJoinPool`. Each `MergeSortTask` recursively splits a range into left and right tasks. One task is forked, the other is computed on the current worker, and then the first task is joined. The two sorted ranges are merged after both complete.

When a range is no larger than the configured threshold, the task delegates that range to `SequentialMergeSort`.

- Uses Java's Fork/Join work-stealing framework.
- The threshold limits task creation overhead.
- Child tasks work on disjoint array ranges, which are merged after both complete.

## Team integration guide

The project uses a small shared interface so team members can work independently:

| Component | Responsibility | Integration contract |
| --- | --- | --- |
| `SortAlgorithm.java` | Shared interface | Keep the `void sort(int[] array)` method unchanged. |
| `SequentialMergeSort.java` | Sequential implementation | Implements `SortAlgorithm`; exposes the static `merge` helper used by the parallel implementation. |
| `ParallelMergeSort.java` | Parallel implementation | Implements `SortAlgorithm`; constructor accepts a positive threshold. |
| `TestValidation.java` | Correctness checks | Compare results with `Arrays.sort()`. |
| `SortBenchmark.java` | Performance measurement | Accept implementations through the `SortAlgorithm` interface. |
| `Main.java` | Interactive demonstration | Reads input and demonstrates sorting. |

### Integration checklist

1. Agree on the interface before implementing separate components.
2. Keep class names, method signatures, and constructor parameters consistent.
3. Do not add a package declaration to only some files; either keep all files in the default package or update all imports and paths together.
4. Compile all Java files together from the project root.
5. Run `TestValidation` after merging changes.
6. Run benchmarks only after correctness tests pass.

## Current implementation notes

- `Main` demonstrates the sequential implementation; it does not currently offer a menu to select algorithms.
- `SortBenchmark` provides the benchmark runner as a reusable method; the separate `BenchmarkMain` example above is the entry point.
- `ParallelMergeSort` creates and shuts down a Fork/Join pool for each call to `sort`. This is straightforward for the course project, although reusing a pool may be worth exploring in a future optimization.
- No performance outcome is guaranteed: parallel sorting can be slower for small arrays because task and pool-management overhead may outweigh parallel work.

## Troubleshooting

**`javac` or `java` is not recognized**  
Install a JDK and configure your system `PATH` (or invoke the executables using their full paths).

**`error: file not found: *.java`**  
Run the command from the folder containing the source files.

**The parallel version is slower**  
Try larger input arrays and experiment with the threshold. Parallel overhead is expected to matter more for smaller inputs.

## License

No license has been specified in this repository. Ask the repository owner before reusing or redistributing this code outside the intended project context.
