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

The validation program checks both implementations against Java's built-in `Arrays.sort()`. It includes null input, empty and single-element arrays, sorted and reverse-sorted arrays, duplicates, negative values, integer minimum/maximum boundaries, and a large random array.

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

The benchmark performs **2 warm-up iterations** and **5 measured runs** for each algorithm and input. It tests Random, Already Sorted, and Reverse Sorted inputs at 1,000, 10,000, 100,000, and 1,000,000 elements. It evaluates three Fork/Join thresholds (1,000, 10,000, and 50,000), compares against `Arrays.sort()` and `Arrays.parallelSort()`, validates each parallel result, and calculates speedup. Each measured run sorts a fresh copy of the original array. Results are printed and exported to `benchmark-results.csv`.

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

The threshold is the partition size at which the parallel implementation stops creating smaller Fork/Join tasks and completes that partition sequentially. The benchmark tests 1,000, 10,000, and 50,000. A low threshold can create many tasks and increase scheduling overhead. A high threshold reduces task creation but may leave fewer tasks available to occupy worker threads. The best value depends on input size and hardware; use the CSV results rather than assuming one threshold is always best.

## Benchmark Output

After running `java BenchmarkMain`, open `benchmark-results.csv` in a spreadsheet application to inspect all measured combinations. The CSV includes input size, input pattern, threshold, sequential time, parallel time, Java baseline times, and speedup. Timings are machine- and runtime-dependent; rerun the benchmark on the presentation machine and use those results in the final report.

## Project Notes

- Core sorting implementations are separate from the GUI.
- The project does not require external libraries.
- Generated compilation files and IDE-specific settings are not required for building and running the project.
- Benchmark timings should be interpreted in the context of the machine and runtime environment used.
