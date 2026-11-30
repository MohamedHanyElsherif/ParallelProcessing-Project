import java.util.Arrays;
import java.util.Random;

public class SortBenchmark {
    private static final int[] ArraySizes = {10000, 100000, 1000000};
    private static final int[] Thresholds = {1000, 10000, 50000};
    private static final int WarmupRuns = 2;
    private static final int MeasuredRuns = 5;

    public static void RunBenchmarks() {
        String[] Patterns = {"Random", "Reverse Sorted", "Already Sorted"};

        System.out.println("Parallel Merge Sort Benchmark");
        System.out.println("Warm-up runs: " + WarmupRuns + " | Measured runs: " + MeasuredRuns);
        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println();

        for (int Size : ArraySizes) {
            for (String Pattern : Patterns) {
                int[] Original = GenerateArray(Size, Pattern);
                double SequentialTime = Measure(new SequentialMergeSort(), Original);

                System.out.println("Array Size: " + Size + " | Pattern: " + Pattern);
                PrintResult("Sequential Merge Sort", SequentialTime, SequentialTime);

                for (int Threshold : Thresholds) {
                    SortAlgorithm ParallelSorter = new ParallelMergeSort(Threshold);
                    double ParallelTime = Measure(ParallelSorter, Original);
                    PrintResult("Parallel Merge Sort (Threshold " + Threshold + ")",
                            ParallelTime, SequentialTime);
                }

                double JavaSortTime = Measure(new JavaSort(), Original);
                double JavaParallelSortTime = Measure(new JavaParallelSort(), Original);
                PrintResult("Arrays.sort()", JavaSortTime, SequentialTime);
                PrintResult("Arrays.parallelSort()", JavaParallelSortTime, SequentialTime);
                System.out.println();
            }
        }
    }

    private static void PrintResult(String Name, double Time, double SequentialTime) {
        double Speedup = Time == 0.0 ? 0.0 : SequentialTime / Time;
        System.out.printf("%-48s %12.3f ms %10.3fx speedup%n", Name, Time, Speedup);
    }

    private static double Measure(SortAlgorithm Algorithm, int[] Original) {
        long TotalNanos = 0;

        for (int Run = 0; Run < WarmupRuns + MeasuredRuns; Run++) {
            int[] Copy = Original.clone();
            long Start = System.nanoTime();
            Algorithm.Sort(Copy);
            long End = System.nanoTime();

            if (Run >= WarmupRuns) {
                TotalNanos += End - Start;
            }

            if (!IsSorted(Copy)) {
                throw new IllegalStateException("A benchmark algorithm returned an unsorted array.");
            }
        }

        return TotalNanos / (double) MeasuredRuns / 1_000_000.0;
    }

    public static double MeasureTime(SortAlgorithm Algorithm, int[] Original) {
        return Measure(Algorithm, Original);
    }

    public static double MeasureJavaSort(int[] Original) {
        int[] Copy = Original.clone();
        long Start = System.nanoTime();
        Arrays.sort(Copy);
        return (System.nanoTime() - Start) / 1_000_000.0;
    }

    public static int[] GenerateRandomArray(int Size) {
        return GenerateArray(Size, "Random");
    }

    public static int[] GenerateReverseArray(int Size) {
        return GenerateArray(Size, "Reverse Sorted");
    }

    private static int[] GenerateArray(int Size, String Pattern) {
        int[] Array = new int[Size];

        if ("Random".equals(Pattern)) {
            Random Generator = new Random(42);
            for (int Index = 0; Index < Size; Index++) {
                Array[Index] = Generator.nextInt();
            }
        } else if ("Reverse Sorted".equals(Pattern)) {
            for (int Index = 0; Index < Size; Index++) {
                Array[Index] = Size - Index;
            }
        } else {
            for (int Index = 0; Index < Size; Index++) {
                Array[Index] = Index;
            }
        }

        return Array;
    }

    private static boolean IsSorted(int[] Array) {
        for (int Index = 1; Index < Array.length; Index++) {
            if (Array[Index - 1] > Array[Index]) {
                return false;
            }
        }
        return true;
    }

    private static class JavaSort implements SortAlgorithm {
        @Override
        public void Sort(int[] Array) {
            Arrays.sort(Array);
        }
    }

    private static class JavaParallelSort implements SortAlgorithm {
        @Override
        public void Sort(int[] Array) {
            Arrays.parallelSort(Array);
        }
    }
}
