package service;

import ds.MyHashTable;
import ds.MyQueue;
import model.*;

public class BookingService {
    private final MyHashTable<String, SuatChieu> suatTable = new MyHashTable<>();
    private final MyHashTable<String, VeXemPhim> veTable = new MyHashTable<>();
    /** maSuat -> các vé đang giữ, theo thứ tự tạo (cũng là thứ tự hết hạn). */
    private final MyHashTable<String, MyQueue<VeXemPhim>> dangGiu = new MyHashTable<>();
    private final MyQueue<String> thongBao = new MyQueue<>();
    private int soVe = 0;

    public void themSuat(SuatChieu s) {
        suatTable.put(s.maSuat, s);
        dangGiu.put(s.maSuat, new MyQueue<>());
    }

    public SuatChieu capNhat(String maSuat, long now) {
        SuatChieu s = suatTable.get(maSuat);
        if (s == null) throw new IllegalArgumentException("Không có suất " + maSuat);
        return s;
    }

    public VeXemPhim datVe(String maSuat, String ten, int k, long now) {
        SuatChieu s = capNhat(maSuat, now);
        kiemTra(s, ten, k);
        if (!s.hangDoi.isEmpty()) return null;   // FIFO chặt: khách mới không chen hàng
        return giuGhe(s, ten, k, now);
    }

    public boolean xacNhanVe(String maVe, long now) {
        VeXemPhim v = timVe(maVe, now);
        if (v == null || v.trangThai != VeXemPhim.TrangThai.HELD) return false;
        suatTable.get(v.maSuat).seatMap.confirm(v.hang, v.cot, v.soGhe);
        v.trangThai = VeXemPhim.TrangThai.BOOKED;
        return true;
    }

    public boolean huyVe(String maVe, long now) {
        VeXemPhim v = timVe(maVe, now);
        if (v == null || (v.trangThai != VeXemPhim.TrangThai.HELD
                && v.trangThai != VeXemPhim.TrangThai.BOOKED)) return false;
        SuatChieu s = suatTable.get(v.maSuat);
        s.seatMap.release(v.hang, v.cot, v.soGhe);
        v.trangThai = VeXemPhim.TrangThai.HUY;
        xuLyHangDoi(s, now);
        return true;
    }

    public VeXemPhim timVe(String maVe, long now) {
        VeXemPhim v = veTable.get(maVe);
        if (v != null) capNhat(v.maSuat, now);
        return v;
    }

    public void dangKyCho(String maSuat, String ten, int k, long now) {
        SuatChieu s = capNhat(maSuat, now);
        kiemTra(s, ten, k);
        s.hangDoi.enqueue(new YeuCauCho(ten, k, now));
        xuLyHangDoi(s, now);
    }
         public void xuLyHangDoi(SuatChieu s, long now) {
        while (!s.hangDoi.isEmpty()) {
            YeuCauCho y = s.hangDoi.peek();
            VeXemPhim v = giuGhe(s, y.tenKhach, y.soGhe, now);
            if (v == null) break;
            s.hangDoi.dequeue();
            thongBao.enqueue("Đã cấp ghế cho người chờ " + y.tenKhach + ": " + v.maVe
                    + " (xác nhận trong 5 phút)");
        }
    }
    private VeXemPhim giuGhe(SuatChieu s, String ten, int k, long now) {
        int[] p = s.seatMap.findBestBlock(k);
        if (p == null) return null;
        s.seatMap.hold(p[0], p[1], k, now);
        String ma = String.format("V%06d", ++soVe);
        VeXemPhim v = new VeXemPhim(ma, s.maSuat, p[0], p[1], k, ten, now);
        veTable.put(ma, v);
        dangGiu.get(s.maSuat).enqueue(v);
        return v;
    }

    private void kiemTra(SuatChieu s, String ten, int k) {
        if (ten == null || ten.trim().isEmpty())
            throw new IllegalArgumentException("Tên khách không được trống");
        if (k < 1 || k > s.seatMap.getCols())
            throw new IllegalArgumentException("Số ghế phải từ 1 đến " + s.seatMap.getCols());
    }

    public String layThongBao() { return thongBao.dequeue(); }
}
