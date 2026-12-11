import java.io.PrintWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

public class SortBenchmark {
    private static final int[] SIZES = {1000, 10000, 100000, 1000000};
    private static final int[] THRESHOLDS = {1000, 10000, 50000};
    private static final int RUNS = 5;
    private static final int WARMUP = 2;
    private static final long SEED = 20261211L;

    public static int[] GenerateRandomArray(int size) {
        int[] array = new int[size];
        Random random = new Random(SEED + size);
        for (int i = 0; i < size; i++) array[i] = random.nextInt(200001) - 100000;
        return array;
    }

    public static int[] GenerateSortedArray(int size) {
        int[] array = new int[size];
        for (int i = 0; i < size; i++) array[i] = i;
        return array;
    }

    public static int[] GenerateReverseArray(int size) {
        int[] array = new int[size];
        for (int i = 0; i < size; i++) array[i] = size - i;
        return array;
    }

    public static double MeasureTime(SortAlgorithm algorithm, int[] original) {
        long total = 0;
        for (int i = 0; i < WARMUP + RUNS; i++) {
            int[] copy = original.clone();
            long start = System.nanoTime();
            algorithm.Sort(copy);
            long elapsed = System.nanoTime() - start;
            if (i >= WARMUP) total += elapsed;
        }
        return total / (double) RUNS / 1_000_000.0;
    }

    private static double measureJavaSort(int[] original, boolean parallel) {
        long total = 0;
        for (int i = 0; i < WARMUP + RUNS; i++) {
            int[] copy = original.clone();
            long start = System.nanoTime();
            if (parallel) Arrays.parallelSort(copy); else Arrays.sort(copy);
            long elapsed = System.nanoTime() - start;
            if (i >= WARMUP) total += elapsed;
        }
        return total / (double) RUNS / 1_000_000.0;
    }

    public static boolean CheckCorrectness(SortAlgorithm algorithm, int[] original) {
        int[] expected = original.clone();
        int[] actual = original.clone();
        Arrays.sort(expected);
        algorithm.Sort(actual);
        return Arrays.equals(expected, actual);
    }

    public static void RunBenchmarks(SortAlgorithm sequential) {
        run(sequential, null);
    }

    public static void RunBenchmarks(SortAlgorithm sequential, SortAlgorithm ignoredParallel) {
        run(sequential, null);
    }

    private static void run(SortAlgorithm sequential, String csvPath) {
        try (PrintWriter csv = new PrintWriter("benchmark-results.csv")) {
            csv.println("size,pattern,threshold,sequential_ms,parallel_ms,arrays_sort_ms,arrays_parallel_sort_ms,speedup");
            System.out.println("Warm-up runs: " + WARMUP + " | Measured runs: " + RUNS);
            System.out.println("Thresholds: " + Arrays.toString(THRESHOLDS));
            for (int size : SIZES) {
                int[][] inputs = {GenerateRandomArray(size), GenerateSortedArray(size), GenerateReverseArray(size)};
                String[] patterns = {"Random", "Already Sorted", "Reverse Sorted"};
                for (int p = 0; p < inputs.length; p++) {
                    int[] input = inputs[p];
                    double seq = MeasureTime(sequential, input);
                    double java = measureJavaSort(input, false);
                    double javaParallel = measureJavaSort(input, true);
                    System.out.printf("%nSize: %,d | Pattern: %s%n", size, patterns[p]);
                    System.out.printf("Sequential: %.3f ms | Arrays.sort: %.3f ms | Arrays.parallelSort: %.3f ms%n", seq, java, javaParallel);
                    for (int threshold : THRESHOLDS) {
                        ParallelMergeSort parallel = new ParallelMergeSort(threshold);
                        if (!CheckCorrectness(parallel, input)) throw new IllegalStateException("Parallel result mismatch at size " + size + ", threshold " + threshold);
                        double par = MeasureTime(parallel, input);
                        double speedup = par == 0 ? 0 : seq / par;
                        System.out.printf("Threshold: %,d | Parallel: %.3f ms | Speedup: %.2fx%n", threshold, par, speedup);
                        csv.printf("%d,%s,%d,%.6f,%.6f,%.6f,%.6f,%.6f%n", size, patterns[p], threshold, seq, par, java, javaParallel, speedup);
                    }
                }
            }
            System.out.println("\nCSV results saved to benchmark-results.csv");
        } catch (IOException e) {
            throw new RuntimeException("Unable to write benchmark results", e);
        }
    }
}
