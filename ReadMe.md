# Parallel Processing Project

A Java project that implements **Sequential Merge Sort** and **Parallel Merge Sort** using Java's **Fork/Join Framework**. It includes correctness validation, performance benchmarking, and a Java Swing GUI for visualizing the sorting process.

## Requirements

- JDK 8 or later
- No external libraries required

## Project Structure

| File / Folder | Purpose |
|---|---|
| `Main.java` | Interactive sorting program |
| `GUI.java` | Java Swing GUI for Merge Sort visualization |
| `SortAlgorithm.java` | Shared sorting interface |
| `SequentialMergeSort.java` | Sequential Merge Sort implementation |
| `ParallelMergeSort.java` | Fork/Join parallel implementation using `RecursiveAction` |
| `TestValidation.java` | Correctness and validation tests |
| `SortBenchmark.java` | Benchmark input generation, timing, correctness checks, and speedup calculation |
| `BenchmarkMain.java` | Benchmark execution entry point |
| `Docs/` | Project documentation |

## Compile

Run the following command from the project root:

```bash
javac *.java
```

## Run the Interactive Program

```bash
java Main
```

Enter the number of elements, followed by the integer values to sort.

## Run the GUI

```bash
java GUI
```

The GUI provides an interactive way to explore the Merge Sort process. It supports entering an array, generating random values, selecting the sorting algorithm, configuring the threshold, and navigating through the visualization steps.

The visualization illustrates the divide-and-conquer split and merge process. It is intended as an educational representation, not as a live trace of Fork/Join worker-thread scheduling.

## Run Validation Tests

```bash
java TestValidation
```

The validation program checks the sequential and parallel implementations against the result produced by Java's built-in `Arrays.sort()`.

The test cases cover:

- Empty arrays
- Single-element arrays
- Already sorted arrays
- Reverse-sorted arrays
- Random arrays
- Duplicate values
- Negative numbers
- Large arrays

## Run Benchmarks

```bash
java BenchmarkMain
```

The benchmark compares four sorting approaches:

- Sequential Merge Sort
- Parallel Merge Sort
- Java's built-in `Arrays.sort()`
- Java's built-in `Arrays.parallelSort()`

It evaluates the following array sizes:

- 1,000 elements
- 10,000 elements
- 100,000 elements
- 1,000,000 elements

For each size, it tests random and reverse-sorted input patterns.

The benchmark performs **2 warm-up iterations** and **5 measured runs** for each algorithm and input. Each run sorts a fresh copy of the original array, and the reported execution time is the average of the measured runs. The custom sorting implementations are checked for correctness before their performance is measured.

### Speedup

The benchmark calculates speedup using:

```text
Speedup = Sequential Merge Sort Time / Parallel Merge Sort Time
```

- A speedup greater than `1` means Parallel Merge Sort was faster in that test.
- A speedup less than `1` means Sequential Merge Sort was faster in that test.

Benchmark results depend on hardware, processor count, JDK version, array size, threshold, and system load. Parallel execution does not guarantee better performance for every input size.

## Design

The project follows an object-oriented design using a shared `SortAlgorithm` interface.

- `SequentialMergeSort` implements the traditional recursive Merge Sort algorithm.
- `ParallelMergeSort` uses Java's Fork/Join framework and `RecursiveAction` to divide the work into smaller tasks.
- A configurable **threshold** determines when a partition is small enough to be sorted sequentially instead of creating more parallel tasks.
- `SortBenchmark` handles benchmark input generation, performance measurements, correctness checks, and speedup calculation.
- `TestValidation` checks the correctness of the sorting implementations.
- `GUI` provides an interactive visualization of the sorting process.

## Understanding the Threshold

The threshold is the partition size at which the parallel implementation stops creating smaller Fork/Join tasks and switches to sequential sorting for that partition.

A low threshold can create more tasks and increase task-management overhead. A high threshold creates fewer tasks and may reduce the available parallelism. The effect of the threshold should be evaluated using benchmark results.

## Project Notes

- Core sorting implementations are separate from the GUI.
- The project does not require external libraries.
- Generated compilation files and IDE-specific settings are not required for building and running the project.
- Benchmark timings should be interpreted in the context of the machine and runtime environment used.
