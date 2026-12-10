public class BenchmarkMain {
    public static void main(String[] args) {
        SortBenchmark.runBenchmarks(
            new SequentialMergeSort(),
            new ParallelMergeSort(1000)
        );
    }
}
