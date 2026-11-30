# Parallel Processing Project

A Java project that implements Sequential Merge Sort and Parallel Merge Sort using the Fork/Join framework. It checks correctness and compares performance with Java's built-in sorting methods.

## Requirements

- JDK 8 or later
- No external libraries

## Source Code

All implementation source code is stored as individual `.java` files in the project root. The uploaded ZIP archives were redundant snapshots of older project versions and have been removed. Compiled `.class` files are not required because Java can generate them from the source files during compilation.

## Project Files

| File | Purpose |
| --- | --- |
| `Main.java` | Interactive sorting program |
| `SortAlgorithm.java` | Shared sorting interface |
| `SequentialMergeSort.java` | Sequential implementation |
| `ParallelMergeSort.java` | Fork/Join implementation |
| `TestValidation.java` | Correctness tests |
| `SortBenchmark.java` | Benchmark and speedup calculations |
| `BenchmarkMain.java` | Benchmark entry point |
| `Docs/` | Project documentation |

## Compile

Run from the project root:

```bash
javac *.java
```

## Run the Interactive Program

```bash
java Main
```

Choose the sequential or parallel implementation. For the parallel version, enter a positive threshold and a parallelism value. Enter 0 for parallelism to use the number of available processors.

## Run Validation

```bash
java TestValidation
```

The test program checks empty and null arrays, one-element arrays, sorted and reverse-sorted arrays, random values, duplicates, negative values, integer boundaries, and large arrays. Every result is compared with `Arrays.sort()`.

## Run Benchmarks

```bash
java BenchmarkMain
```

The benchmark compares:

- Sequential Merge Sort
- Parallel Merge Sort with thresholds 1,000, 10,000, and 50,000
- `Arrays.sort()`
- `Arrays.parallelSort()`

It uses array sizes 10,000, 100,000, and 1,000,000, with random, reverse-sorted, and already-sorted input. Each measurement has two warm-up runs and five measured runs.

The program prints average runtime and speedup. Speedup is calculated as:

```text
Speedup = Sequential Merge Sort Time / Compared Algorithm Time
```

Array copying is outside the timed section. Creating and shutting down the custom ForkJoinPool is included in the Parallel Merge Sort time. Results depend on the computer, JDK, processor count, threshold, and system load.

## Design

Both implementations use the `SortAlgorithm` interface. Sequential Merge Sort divides the array recursively and merges the sorted halves. Parallel Merge Sort uses `RecursiveAction` tasks inside a `ForkJoinPool`. Tasks work on separate array ranges, and the threshold switches small ranges to sequential sorting.

See `Docs/Contributing.md` for team integration guidance and `Docs/ParallelProcessingProjectDocumentation.pdf` for the project document.
