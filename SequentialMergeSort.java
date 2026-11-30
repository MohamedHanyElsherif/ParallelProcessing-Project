public class SequentialMergeSort implements SortAlgorithm {

    @Override
    public void Sort(int[] Array) {
        if (Array == null || Array.length < 2) {
            return;
        }
        SortRange(Array, 0, Array.length - 1);
    }

    public static void SortRange(int[] Array, int Left, int Right) {
        if (Array == null || Left >= Right) {
            return;
        }
        MergeSort(Array, Left, Right);
    }

    private static void MergeSort(int[] Array, int Left, int Right) {
        if (Left >= Right) {
            return;
        }

        int Middle = Left + (Right - Left) / 2;
        MergeSort(Array, Left, Middle);
        MergeSort(Array, Middle + 1, Right);
        Merge(Array, Left, Middle, Right);
    }

    public static void Merge(int[] Array, int Left, int Middle, int Right) {
        int[] Temporary = new int[Right - Left + 1];
        int LeftIndex = Left;
        int RightIndex = Middle + 1;
        int TargetIndex = 0;

        while (LeftIndex <= Middle && RightIndex <= Right) {
            if (Array[LeftIndex] <= Array[RightIndex]) {
                Temporary[TargetIndex++] = Array[LeftIndex++];
            } else {
                Temporary[TargetIndex++] = Array[RightIndex++];
            }
        }

        while (LeftIndex <= Middle) {
            Temporary[TargetIndex++] = Array[LeftIndex++];
        }

        while (RightIndex <= Right) {
            Temporary[TargetIndex++] = Array[RightIndex++];
        }

        System.arraycopy(Temporary, 0, Array, Left, Temporary.length);
    }
}
