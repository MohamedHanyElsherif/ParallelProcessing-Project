import java.util.Scanner;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.print("Enter number of elements: ");
        int n = input.nextInt();

        int[] numbers = new int[n];

        System.out.println("Enter " + n + " numbers:");

        for (int i = 0; i < n; i++) {
            numbers[i] = input.nextInt();
        }

        SortAlgorithm sorter = new SequentialMergeSort();

        System.out.println("Before sorting:");
        System.out.println(Arrays.toString(numbers));

        sorter.sort(numbers);

        System.out.println("After sorting:");
        System.out.println(Arrays.toString(numbers));

        input.close();
    }
}