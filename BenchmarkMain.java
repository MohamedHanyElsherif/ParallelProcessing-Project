public class BenchmarkMain {
    public static void main(String[] args) {
        System.out.println("Starting Sequential vs Parallel Merge Sort Benchmark...");
        SortBenchmark.RunBenchmarks(new SequentialMergeSort());
    }
}
