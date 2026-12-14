package service;

import ds.MyHashTable;
import model.SuatChieu;
import model.VeXemPhim;

/** Luồng nghiệp vụ: đặt, xác nhận, hủy, đăng ký chờ, tự cấp ghế. Người phụ trách: Thế Hoàng.
 *  Mọi thao tác gọi releaseExpired(now) ở đầu. */
public class BookingService {
    private final MyHashTable<String, VeXemPhim> veTable = new MyHashTable<>();
    private final MyHashTable<String, SuatChieu> suatTable = new MyHashTable<>();

    public void themSuat(SuatChieu s) { /* TODO */ }
    public VeXemPhim datVe(String maSuat, String tenKhach, int k, long now) { return null; /* TODO */ }
    public boolean xacNhanVe(String maVe, long now) { return false; /* TODO */ }
    public boolean huyVe(String maVe, long now) { return false; /* TODO */ }
    public boolean dangKyCho(String maSuat, String tenKhach, int k, long now) { return false; /* TODO */ }
    public void xuLyHangDoi(SuatChieu suat, long now) { /* TODO: FIFO chặt */ }
}
