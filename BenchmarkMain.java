public class BenchmarkMain {
    public static void main(String[] args) {
        SortAlgorithm sequential = new SequentialMergeSort();
        SortAlgorithm parallel = new ParallelMergeSort(4);
        SortBenchmark.runBenchmarks(sequential, parallel);
    }
}
