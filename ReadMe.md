# Parallel Processing Project

A Java project implementing Sequential Merge Sort and Parallel Merge Sort using the Fork/Join framework.

## Requirements

- JDK 8 or later
- No external libraries

## Project Files

| File | Purpose |
| --- | --- |
| `Main.java` | Interactive program for choosing a sorting algorithm |
| `SortAlgorithm.java` | Common sorting interface |
| `SequentialMergeSort.java` | Sequential Merge Sort implementation |
| `ParallelMergeSort.java` | Parallel Merge Sort using Fork/Join |
| `TestValidation.java` | Correctness tests |
| `SortBenchmark.java` | Performance benchmark |
| `BenchmarkMain.java` | Benchmark entry point |
| `Docs/` | Project documentation |

All source files are maintained separately as `.java` files. ZIP archives and compiled `.class` files are not needed in the repository.

## Compile

Run from the project root:

```bash
javac *.java
```

## Run the Program

```bash
java Main
```

Choose Sequential Merge Sort or Parallel Merge Sort. The parallel option asks for a threshold.

## Run Validation

```bash
java TestValidation
```

The validation program checks empty arrays, one-element arrays, sorted arrays, reverse-sorted arrays, random values, duplicates, negative values, integer boundary values, and a larger random array. Results are checked against Java's `Arrays.sort()`.

## Run the Benchmark

```bash
java BenchmarkMain
```

The benchmark compares Sequential Merge Sort, Parallel Merge Sort, and Java's `Arrays.sort()`. It uses random and reverse-sorted input arrays with sizes of 1,000, 10,000, and 100,000 elements. It performs two warm-up runs and five measured runs.

The parallel benchmark currently uses a fixed threshold. Benchmark results depend on the computer and system load. Pool creation is included in the measured Parallel Merge Sort call.

## Design Overview

Both sorting implementations follow the `SortAlgorithm` interface. Sequential Merge Sort divides the array recursively and merges the sorted halves. Parallel Merge Sort uses `RecursiveAction` tasks and a `ForkJoinPool`; small segments are handled sequentially according to the threshold.

See `Docs/Contributing.md` for team integration guidance and `Docs/ParallelProcessingProjectDocumentation.pdf` for the project documentation.
