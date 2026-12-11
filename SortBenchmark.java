import java.util.Arrays;
import java.util.Random;
public class SortBenchmark {
    private static final int[] SIZES ={
            1000,10000,100000,1000000
    };
    private static final int RUNS =5;
    private static final int WARMUP =2;

    public static int[] GenerateRandomArray(int size){
        int[] array = new int[size];
        Random random = new Random();
        for (int i=0;i<size;i++){
            array[i]= random.nextInt(100000);
        }
        return array;
    }

    public static int[] GenerateReverseArray(int size){
        int[] array =new int [size];
        for(int i=0;i<size;i++){
            array[i]= size-i;
        }
        return array;
    }

    public static double MeasureTime(SortAlgorithm algorithm, int[] original){
        long totalTime = 0;
        for(int i=0;i<WARMUP + RUNS;i++){
            int[] copy = original.clone();
            long start= System.nanoTime();
            algorithm.Sort(copy);
            long end =System.nanoTime();
            if(i>= WARMUP){
                totalTime +=(end-start);
            }
        }
        return totalTime/(double) RUNS/1000000.0;
    }

    public static double MeasureJavaSort(int[] original){
        long totalTime =0;
        for(int i=0;i< WARMUP+RUNS;i++){
            int[] copy= original.clone();
            long start= System.nanoTime();
            Arrays.sort(copy);
            long end= System.nanoTime();
            if(i>=WARMUP){
                totalTime+=(end-start);
            }
        }
        return totalTime/(double) RUNS /1000000.0;
    }

    public static double MeasureJavaParallelSort(int[] original) {
        long totalTime = 0;
        for (int i = 0; i < WARMUP + RUNS; i++) {
            int[] copy = original.clone();
            long start = System.nanoTime();
            Arrays.parallelSort(copy);
            long end = System.nanoTime();
            if (i >= WARMUP) {
                totalTime += (end - start);
            }
        }
        return totalTime / (double) RUNS / 1000000.0;
    }
    public static boolean CheckCorrectness(
            SortAlgorithm algorithm, int[] original) {
        int[] expected = original.clone();
        int[] actual = original.clone();
        Arrays.sort(expected);
        algorithm.Sort(actual);
        return Arrays.equals(expected, actual);
    }

    public static void RunBenchmarks(
            SortAlgorithm sequential, SortAlgorithm parallel) {
        for (int size : SIZES) {
            System.out.println("\nArray size: " + size);
            int[][] testCases = {
                    GenerateRandomArray(size),
                    GenerateReverseArray(size)
            };
            String[] patterns = {"Random", "Reverse Sorted"};
            for (int i = 0; i < testCases.length; i++) {
                int[] original = testCases[i];
                System.out.println("\nPattern: " + patterns[i]);
                boolean sequentialCorrect =
                        CheckCorrectness(sequential, original);
                boolean parallelCorrect =
                        CheckCorrectness(parallel, original);
                System.out.println("Correctness Results:");
                System.out.println("Sequential Merge Sort: " + sequentialCorrect);
                System.out.println("Parallel Merge Sort: " + parallelCorrect);
                if (!sequentialCorrect || !parallelCorrect) {
                    System.out.println("Benchmark skipped: Incorrect sorting result!");
                    continue;
                }
                double sequentialTime = MeasureTime(sequential, original);
                double parallelTime = MeasureTime(parallel, original);
                double javaTime = MeasureJavaSort(original);
                double javaParallelTime = MeasureJavaParallelSort(original);
                double speedup = 0;
                if (parallelTime > 0) {
                    speedup = sequentialTime / parallelTime;
                }
                System.out.println("\nBenchmark Results:");
                System.out.println("Sequential Merge Sort: " + sequentialTime + " ms");
                System.out.println("Parallel Merge Sort: " + parallelTime + " ms");
                System.out.println("Java Arrays.sort(): " + javaTime + " ms");
                System.out.println("Java Arrays.parallelSort(): " + javaParallelTime + " ms");
                if (parallelTime > 0) {
                    System.out.println("Speedup (Sequential / Parallel): " + speedup);
                } else {
                    System.out.println("Speedup: Undefined (Parallel time is zero)");
                }
            }
        }
    }
}