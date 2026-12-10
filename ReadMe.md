# Parallel Processing Project

A Java project that implements Sequential Merge Sort and Parallel Merge Sort using the Fork/Join framework.

## Requirements

- JDK 8 or later
- No external libraries

## Project Files

| File | Purpose |
| --- | --- |
| `Main.java` | Interactive sequential sorting program |
| `SortAlgorithm.java` | Shared sorting interface |
| `SequentialMergeSort.java` | Sequential implementation and shared merge helper |
| `ParallelMergeSort.java` | Fork/Join parallel implementation |
| `TestValidation.java` | Correctness tests |
| `SortBenchmark.java` | Benchmarking utilities |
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

Enter the number of elements, then enter the values to sort.

## Run Validation

```bash
java TestValidation
```

The validation program tests the sequential and parallel implementations against Java's `Arrays.sort()`.

## Run Benchmarks

```bash
java BenchmarkMain
```

The benchmark compares Sequential Merge Sort, Parallel Merge Sort, and Java's `Arrays.sort()`. It uses array sizes 1,000, 10,000, and 100,000, with random and reverse-sorted inputs. Each measurement includes two warm-up runs and five measured runs.

The parallel implementation uses a threshold of 1,000 in the benchmark entry point. Benchmark results depend on the computer, JDK, processor count, and system load.

## Design

Both sorting implementations use the `SortAlgorithm` interface. Sequential Merge Sort divides the array recursively and merges the sorted halves. Parallel Merge Sort uses `RecursiveAction` tasks inside a `ForkJoinPool`. Small ranges are sorted sequentially when they reach the configured threshold.
