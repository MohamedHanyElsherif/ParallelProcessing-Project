import java.util.Arrays;
import java.util.Scanner;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    runSequentialSort();
                    break;
                case 2:
                    runParallelSort();
                    break;
                case 3:
                    runBothAndCompare();
                    break;
                case 4:
                    TestValidation.main(new String[0]);
                    break;
                case 5:
                    SortBenchmark.RunBenchmarks(new SequentialMergeSort());
                    break;
                case 6:
                    GUI.main(new String[0]);
                    break;
                case 0:
                    System.out.println("Exiting Parallel Merge Sort Project.");
                    return;
                default:
                    System.out.println("Invalid option. Please choose from 0 to 6.");
            }

            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("======================================");
        System.out.println("       PARALLEL MERGE SORT");
        System.out.println("======================================");
        System.out.println("1. Run Sequential Merge Sort");
        System.out.println("2. Run Parallel Merge Sort");
        System.out.println("3. Run Both and Compare");
        System.out.println("4. Run Correctness Validation");
        System.out.println("5. Run Performance Benchmark");
        System.out.println("6. Open GUI Visualizer");
        System.out.println("0. Exit");
        System.out.println("======================================");
    }

    private static void runSequentialSort() {
        int[] original = readArray();
        int[] values = original.clone();

        System.out.println("Before sorting:");
        System.out.println(Arrays.toString(values));

        long start = System.nanoTime();
        new SequentialMergeSort().Sort(values);
        long elapsed = System.nanoTime() - start;

        System.out.println("Algorithm: Sequential Merge Sort");
        System.out.println("After sorting:");
        System.out.println(Arrays.toString(values));
        System.out.printf("Execution time: %.3f ms%n", elapsed / 1_000_000.0);
    }

    private static void runParallelSort() {
        int[] original = readArray();
        int threshold = readPositiveInt("Enter parallel threshold: ");
        int[] values = original.clone();

        System.out.println("Before sorting:");
        System.out.println(Arrays.toString(values));

        long start = System.nanoTime();
        new ParallelMergeSort(threshold).Sort(values);
        long elapsed = System.nanoTime() - start;

        System.out.println("Algorithm: Parallel Merge Sort");
        System.out.println("Threshold: " + threshold);
        System.out.println("After sorting:");
        System.out.println(Arrays.toString(values));
        System.out.printf("Execution time: %.3f ms%n", elapsed / 1_000_000.0);
    }

    private static void runBothAndCompare() {
        int[] original = readArray();
        int threshold = readPositiveInt("Enter parallel threshold: ");

        int[] sequentialResult = original.clone();
        int[] parallelResult = original.clone();

        long sequentialStart = System.nanoTime();
        new SequentialMergeSort().Sort(sequentialResult);
        long sequentialTime = System.nanoTime() - sequentialStart;

        long parallelStart = System.nanoTime();
        new ParallelMergeSort(threshold).Sort(parallelResult);
        long parallelTime = System.nanoTime() - parallelStart;

        boolean sameResult = Arrays.equals(sequentialResult, parallelResult);
        double sequentialMs = sequentialTime / 1_000_000.0;
        double parallelMs = parallelTime / 1_000_000.0;
        double speedup = parallelTime == 0 ? 0.0 :
                (double) sequentialTime / parallelTime;

        System.out.println();
        System.out.println("Sequential result:");
        System.out.println(Arrays.toString(sequentialResult));
        System.out.println("Parallel result:");
        System.out.println(Arrays.toString(parallelResult));
        System.out.println("Threshold: " + threshold);
        System.out.println("Results match: " + (sameResult ? "YES" : "NO"));
        System.out.printf("Sequential time: %.3f ms%n", sequentialMs);
        System.out.printf("Parallel time: %.3f ms%n", parallelMs);
        System.out.printf("Speedup: %.2fx%n", speedup);

        if (!sameResult) {
            System.out.println("WARNING: Sequential and parallel results do not match.");
        }
    }

    private static int[] readArray() {
        int size = readNonNegativeInt("Enter number of elements: ");
        int[] values = new int[size];

        if (size == 0) {
            System.out.println("The input array is empty.");
            return values;
        }

        System.out.println("Enter " + size + " integer values:");
        for (int i = 0; i < size; i++) {
            values[i] = readInt("Element " + (i + 1) + ": ");
        }
        return values;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = INPUT.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) return value;
            System.out.println("The value cannot be negative.");
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("The value must be greater than zero.");
        }
    }
}
