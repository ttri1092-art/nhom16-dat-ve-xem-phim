package bench;

import ds.MyHashTable;
import ds.MyQueue;
import model.SeatMap;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;

public class Benchmark {

    static final int[] SIZES = {1000, 10000, 100000};
    static final int RUNS = 5;
    static final int OPS = 1000;
    static final int[][] ROOMS = {{10, 10}, {20, 50}, {100, 100}, {200, 500}};
    static final int BLOCK_SIZE = 4;
    static final int SEAT_OPS = 100;

    // Dung ket qua tim kiem, tranh bo qua phep tinh
    static volatile long result;

    // 1. Sinh du lieu ngau nhien
    public static ArrayList<Integer> generateData(int n) {
        ArrayList<Integer> list = new ArrayList<>();
        Random random = new Random(69);

        for (int i = 0; i < n; i++) {
            list.add(i);
        }

        Collections.shuffle(list, random);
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

    // Bang bam luu ma -> vi tri, cung ket qua voi linearSearch.
    static long measureGet(MyHashTable<Integer, Integer> table, int[] keys) {
        long sum = 0;
        long start = System.nanoTime();
        for (int key : keys) {
            sum += table.get(key);
        }
        long end = System.nanoTime();
        result = sum;
        return end - start;
    }

    static MyQueue<Integer> buildQueue(ArrayList<Integer> data) {
        MyQueue<Integer> queue = new MyQueue<>(data.size());
        for (Integer value : data) {
            queue.enqueue(value);
        }
        return queue;
    }

    static long measureDequeue(ArrayList<Integer> data) {
        MyQueue<Integer> queue = buildQueue(data);
        long sum = 0;
        long start = System.nanoTime();
        for (int i = 0; i < OPS; i++) {
            sum += queue.dequeue();
        }
        long end = System.nanoTime();
        result = sum;
        return end - start;
    }

    // Kiem tra tung ket qua ben ngoai khoang do.
    static void verify(ArrayList<Integer> data, MyHashTable<Integer, Integer> table) {
        MyQueue<Integer> queue = buildQueue(data);
        for (int i = 0; i < data.size(); i++) {
            if (!Integer.valueOf(i).equals(table.get(data.get(i)))) {
                throw new IllegalStateException("Sai vi tri trong MyHashTable tai " + i);
            }
            if (!data.get(i).equals(queue.dequeue())) {
                throw new IllegalStateException("Sai thu tu FIFO tai " + i);
            }
        }
    }

    static long measureBestBlock(SeatMap room) {
        long sum = 0;
        long start = System.nanoTime();
        for (int i = 0; i < SEAT_OPS; i++) {
            int[] block = room.findBestBlock(BLOCK_SIZE);
            sum += 31L * block[0] + block[1];
        }
        long end = System.nanoTime();
        result = sum;
        return end - start;
    }

    // Phong trong, k co dinh. Khi bang khoang cach, chon hang dau tien.
    static void benchmarkSeatMap() throws IOException {
        try (PrintWriter writer = new PrintWriter("seatmap.csv", "UTF-8")) {
            String header = "Rows,Cols,TotalSeats,K,Operations,Median_ms,MeanPerSearch_us";
            writer.println(header);
            System.out.println(header);
            for (int[] size : ROOMS) {
                int rows = size[0], cols = size[1];
                SeatMap room = new SeatMap(rows, cols);
                int[] expected = {(rows - 1) / 2, (cols - BLOCK_SIZE) / 2};
                if (!Arrays.equals(room.findBestBlock(BLOCK_SIZE), expected)) {
                    throw new IllegalStateException("Sai cum ghe giua phong " + rows + "x" + cols);
                }

                measureBestBlock(room); // Khoi dong
                long[] times = new long[RUNS];
                for (int i = 0; i < RUNS; i++) {
                    times[i] = measureBestBlock(room);
                }
                double ms = median(times);
                String row = String.format(Locale.US, "%d,%d,%d,%d,%d,%.6f,%.6f",
                        rows, cols, room.getTotalSeats(), BLOCK_SIZE, SEAT_OPS,
                        ms, ms * 1000 / SEAT_OPS);
                writer.println(row);
                System.out.println(row);
            }
            if (writer.checkError()) throw new IOException("Loi ghi seatmap.csv");
        }
        System.out.println("Da xuat file seatmap.csv");
    }

    public static void main(String[] args) throws IOException {
        try (PrintWriter writer = new PrintWriter("benchmark.csv", "UTF-8")) {
            String header = "N,Operations,LinearSearch_ms,MyHashTable_get_ms,"
                    + "Remove0_ms,MyQueue_dequeue_ms";
            writer.println(header);
            System.out.println(header);

            for (int n : SIZES) {
                ArrayList<Integer> data = generateData(n);
                int[] keys = generateKeys(data);
                MyHashTable<Integer, Integer> table = new MyHashTable<>();
                for (int i = 0; i < n; i++) {
                    table.put(data.get(i), i);
                }
                verify(data, table);

                long[] search = new long[RUNS];
                long[] get = new long[RUNS];
                long[] remove = new long[RUNS];
                long[] dequeue = new long[RUNS];

                // Khoi dong mot lan, sau do do nam lan.
                measureSearch(data, keys);
                measureGet(table, keys);
                measureRemove(data);
                measureDequeue(data);
                for (int i = 0; i < RUNS; i++) {
                    search[i] = measureSearch(data, keys);
                    get[i] = measureGet(table, keys);
                    remove[i] = measureRemove(data);
                    dequeue[i] = measureDequeue(data);
                }

                String row = String.format(Locale.US, "%d,%d,%.6f,%.6f,%.6f,%.6f",
                        n, OPS, median(search), median(get), median(remove), median(dequeue));
                writer.println(row);
                System.out.println(row);
            }
            if (writer.checkError()) {
                throw new IOException("Loi ghi benchmark.csv");
            }
        }
        System.out.println("Da xuat file benchmark.csv");
        System.out.println("Checksum: " + result);
        benchmarkSeatMap();
    }
}
