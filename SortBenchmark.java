import java.util.Arrays;
import java.util.Random;
public class SortBenchmark {
    private static final int[] SIZES ={
        1000,10000,100000
    };
    private static final int RUNS =5;
    private static final int WARMUP =2;
    
    public static int[] generateRandomArray(int size){
        int[] array = new int[size];
        Random random = new Random();
        for (int i=0;i<size;i++){
            array[i]= random.nextInt(100000);
        }
        return array;
    }
    
    public static int[] generateReverseArray(int size){
        int[] array =new int [size];
        for(int i=0;i<size;i++){
            array[i]= size-i;
        }
        return array;
    }
    
    public static double measureTime(SortAlgorithm algorithm, int[] original){
        long totalTime = 0;
        for(int i=0;i<WARMUP + RUNS;i++){
            int[] copy = original.clone();
            long start= System.nanoTime();
            algorithm.sort(copy);
            long end =System.nanoTime();
            if(i>= WARMUP){
                totalTime +=(end-start);
            }
        }
        return totalTime/(double) RUNS/1000000.0;
    }
    
    public static double measureJavaSort(int[] original){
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
    
    public static void runBenchmarks(SortAlgorithm sequential,SortAlgorithm parallel){
        for(int size:SIZES){
            System.out.println("\nArray size: "+size);
            int[][] testCases={
                generateRandomArray(size),
                generateReverseArray(size)
            };
            String[] patterns={"Random","Reverse Sorted"};
            for(int i=0;i<testCases.length;i++){
                int[] original= testCases[i];
                System.out.println("\nPattern: "+patterns[i]);
                double sequentialTime= measureTime(sequential,original);
                double parallelTime= measureTime(parallel,original);
                double javaTime= measureJavaSort(original);
                System.out.println("Sequential Merge Sort: "+sequentialTime+" ms");
                System.out.println("Parallel Merge Sort: "+parallelTime+" ms");
                System.out.println("Java Arrays.sort(): "+javaTime+" ms");
            }
        }
    }   
}
