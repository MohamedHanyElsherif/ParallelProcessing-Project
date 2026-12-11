import java.util.Objects;

public class SequentialMergeSort implements SortAlgorithm {
    @Override
    public void Sort(int[] array) {
        if (array == null || array.length <= 1) return;
        int[] auxiliary = new int[array.length];
        mergeSort(array, auxiliary, 0, array.length - 1);
    }

    private void mergeSort(int[] array, int[] auxiliary, int left, int right) {
        if (left >= right) return;
        int middle = left + (right - left) / 2;
        mergeSort(array, auxiliary, left, middle);
        mergeSort(array, auxiliary, middle + 1, right);
        merge(array, auxiliary, left, middle, right);
    }

    static void merge(int[] array, int[] auxiliary, int left, int middle, int right) {
        int i = left, j = middle + 1;
        for (int k = left; k <= right; k++) {
            if (i > middle) auxiliary[k] = array[j++];
            else if (j > right) auxiliary[k] = array[i++];
            else if (array[i] <= array[j]) auxiliary[k] = array[i++];
            else auxiliary[k] = array[j++];
        }
        System.arraycopy(auxiliary, left, array, left, right - left + 1);
    }

    public static void merge(int[] array, int left, int middle, int right) {
        int[] auxiliary = new int[array.length];
        merge(array, auxiliary, left, middle, right);
    }
}
