package bench;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

public class Benchmark {

    static final int[] SIZES = {1000, 10000, 100000};
    static final int RUNS = 5;
    static final int OPS = 1000;

    // Dung ket qua tim kiem, tranh bo qua phep tinh
    static volatile long result;

    // 1. Sinh du lieu ngau nhien
    public static ArrayList<Integer> generateData(int n) {
        ArrayList<Integer> list = new ArrayList<>();
        Random random = new Random(42);

        for (int i = 0; i < n; i++) {
            list.add(random.nextInt(1000000));
        }

        return list;
    }

    // 2. Sinh cac gia tri can tim
    public static int[] generateKeys(ArrayList<Integer> list) {
        int[] keys = new int[OPS];
        Random random = new Random(123);

        for (int i = 0; i < OPS; i++) {
            keys[i] = list.get(random.nextInt(list.size()));
        }

        return keys;
    }

    // 3. Tim kiem tuyen tinh
    public static int linearSearch(
            ArrayList<Integer> list, int key) {

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == key) {
                return i;
            }
        }

        return -1;
    }

    // 4. Do thoi gian tim kiem
    public static long measureSearch(
            ArrayList<Integer> list, int[] keys) {

        long sum = 0;
        long start = System.nanoTime();

        for (int i = 0; i < OPS; i++) {
            sum += linearSearch(list, keys[i]);
        }

        long end = System.nanoTime();
        result = sum;

        return end - start;
    }

    // 5. Do thoi gian remove(0)
    public static long measureRemove(
            ArrayList<Integer> data) {

        // Sao chep du lieu truoc khi do
        ArrayList<Integer> list = new ArrayList<>(data);

        long sum = 0;
        long start = System.nanoTime();

        for (int i = 0; i < OPS; i++) {
            sum += list.remove(0);
        }

        long end = System.nanoTime();
        result = sum;

        return end - start;
    }

    // 6. Tinh trung vi va doi sang ms
    public static double median(long[] times) {
        Arrays.sort(times);

        return times[times.length / 2] / 1000000.0;
    }

    // 7. Chuong trinh chinh
    public static void main(String[] args)
            throws IOException {

        try (PrintWriter writer =
                     new PrintWriter("benchmark.csv")) {

            writer.println(
                "N,Operations,LinearSearch_ms,Remove0_ms"
            );

            for (int n : SIZES) {

                ArrayList<Integer> data = generateData(n);
                int[] keys = generateKeys(data);

                long[] searchTimes = new long[RUNS];
                long[] removeTimes = new long[RUNS];

                // Chay khoi dong 1 lan
                measureSearch(data, keys);
                measureRemove(data);

                // Chay do chinh thuc 5 lan
                for (int i = 0; i < RUNS; i++) {
                    searchTimes[i] =
                        measureSearch(data, keys);

                    removeTimes[i] =
                        measureRemove(data);
                }

                // Lay trung vi
                double searchMedian = median(searchTimes);
                double removeMedian = median(removeTimes);

                // In ket qua ra man hinh
                System.out.println("N = " + n);

                System.out.printf(
                    Locale.US,
                    "Linear Search: %.6f ms%n",
                    searchMedian
                );

                System.out.printf(
                    Locale.US,
                    "Remove(0): %.6f ms%n",
                    removeMedian
                );

                System.out.println("-------------------");

                // Ghi ket qua vao file CSV
                writer.printf(
                    Locale.US,
                    "%d,%d,%.6f,%.6f%n",
                    n, OPS, searchMedian, removeMedian
                );
            }
        }

        System.out.println("Da xuat file benchmark.csv");
    }
}
