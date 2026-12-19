package test;

import ds.MyHashTable;
import model.SuatChieu;

public class TestMyHashTable {
    public static void main(String[] args) {

        MyHashTable<String, String> table = new MyHashTable<>();

        table.put("V001", "Ve 1");
        table.put("V002", "Ve 2");
        table.put("V003", "Ve 3");

        System.out.println("V001: " + table.get("V001"));
        System.out.println("Co V002: " + table.containsKey("V002"));
        System.out.println("So luong: " + table.size());

        table.remove("V002");

        System.out.println("Sau khi xoa: " + table.size());
        System.out.println("V002 con ton tai: " + table.containsKey("V002"));
        // 6. Kiem tra va cham
        MyHashTable<String, String> collisionTable = new MyHashTable<>();

        collisionTable.put("A", "Du lieu A");
        collisionTable.put("Q", "Du lieu Q");

        System.out.println("A: " + collisionTable.get("A"));
        System.out.println("Q: " + collisionTable.get("Q"));
        System.out.println("So luong: " + collisionTable.size());
        // 7. Kiem tra rehash
        MyHashTable<String, String> rehashTable = new MyHashTable<>();

        for (int i = 1; i <= 13; i++) {
            rehashTable.put("K" + i, "Du lieu " + i);
        }
        System.out.println("So luong sau rehash: " + rehashTable.size());
        System.out.println("Tim K13: " + rehashTable.get("K13"));

        MyHashTable<String, SuatChieu> suatTable
                = new MyHashTable<>();

        SuatChieu suat = new SuatChieu("SC01", "Phim A", 5, 8);

        suatTable.put(suat.maSuat, suat);

// Tìm suất chiếu
        SuatChieu ketQua = suatTable.get("SC01");
    }
}
