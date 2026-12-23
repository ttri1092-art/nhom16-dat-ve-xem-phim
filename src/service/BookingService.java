package service;

import ds.MyHashTable;
import ds.MyQueue;
import model.SeatMap;
import model.SuatChieu;
import model.VeXemPhim;
import model.YeuCauCho;
public class BookingService {
    public static final String HELD = "HELD", PAID = "PAID", CANCELLED = "CANCELLED", EXPIRED = "EXPIRED";

    private final MyHashTable<String, VeXemPhim> veTable = new MyHashTable<>();
    private final MyHashTable<String, SuatChieu> suatTable = new MyHashTable<>();
    private final MyHashTable<String, MyQueue<VeXemPhim>> dangGiu = new MyHashTable<>();
    private final MyQueue<String> thongBao = new MyQueue<>();
    private int soVe = 0;

    public void themSuat(SuatChieu s) {
        if (suatTable.containsKey(s.maSuat))
            throw new IllegalArgumentException("Trùng mã suất " + s.maSuat);
        suatTable.put(s.maSuat, s);
        dangGiu.put(s.maSuat, new MyQueue<>());
    }
    public SuatChieu capNhat(String maSuat, long now) {
        SuatChieu s = suatTable.get(maSuat);
        if (s == null) throw new IllegalArgumentException("Không có suất " + maSuat);
        s.seatMap.releaseExpired(now);
        MyQueue<VeXemPhim> q = dangGiu.get(maSuat);
        while (!q.isEmpty()) {
            VeXemPhim v = q.peek();
            boolean conGiu = HELD.equals(v.trangThai);
            if (conGiu && now < v.thoiDiemTao + SeatMap.HOLD_MS) break;
            if (conGiu) {
                v.trangThai = EXPIRED;
                thongBao.enqueue("Vé " + v.maVe + " của " + v.tenKhach + " đã hết hạn giữ ghế.");
            }
            q.dequeue();
        }
        xuLyHangDoi(s, now);
        return s;
    }
    public VeXemPhim datVe(String maSuat, String tenKhach, int k, long now) {
        SuatChieu s = capNhat(maSuat, now);
        kiemTra(s, tenKhach, k);
        if (!s.hangDoi.isEmpty())   // FIFO chặt: khách mới không chen hàng
            throw new IllegalStateException("Đang có người chờ trước, hãy chọn 5 để đăng ký chờ.");
        VeXemPhim v = giuGhe(s, tenKhach, k, now);
        if (v == null)
            throw new IllegalStateException("Không còn " + k + " ghế liền nhau, hãy chọn 5 để đăng ký chờ.");
        return v;
    }

    /**
     * Đặt k ghế: ưu tiên các ghế liền nhau, nếu không có thì tách thành nhiều vé nhỏ.
     * Trả về hàng đợi các vé đã giữ.
     */
    public MyQueue<VeXemPhim> datVeTach(String maSuat, String tenKhach, int k, long now) {
        SuatChieu s = capNhat(maSuat, now);
        if (tenKhach == null || tenKhach.trim().isEmpty())
            throw new IllegalArgumentException("Tên khách không được trống");
        if (k < 1)
            throw new IllegalArgumentException("Số ghế phải lớn hơn 0");
        if (!s.hangDoi.isEmpty())   // FIFO chặt: khách mới không chen hàng
            throw new IllegalStateException("Đang có người chờ trước, hãy chọn 5 để đăng ký chờ.");
        if (s.seatMap.getFreeCount() < k)
            throw new IllegalStateException("Chỉ còn " + s.seatMap.getFreeCount() + " ghế trống.");

        return giuNhieuGhe(s, tenKhach, k, now);
    }

    public boolean xacNhanVe(String maVe, long now) {
        VeXemPhim v = timVe(maVe, now);
        if (v == null || !HELD.equals(v.trangThai)) return false;
        suatTable.get(v.maSuat).seatMap.confirm(v.hang, v.cotBatDau, v.soGhe);
        v.trangThai = PAID;
        return true;
    }

    public boolean huyVe(String maVe, long now) {
        VeXemPhim v = timVe(maVe, now);
        if (v == null || !(HELD.equals(v.trangThai) || PAID.equals(v.trangThai))) return false;
        SuatChieu s = suatTable.get(v.maSuat);
        s.seatMap.release(v.hang, v.cotBatDau, v.soGhe);
        v.trangThai = CANCELLED;
        xuLyHangDoi(s, now);
        return true;
    }

    /** Tra cứu vé (đã cập nhật hết hạn). Trả null nếu không có mã. */
    public VeXemPhim timVe(String maVe, long now) {
        VeXemPhim v = veTable.get(maVe);
        if (v != null) capNhat(v.maSuat, now);
        return v;
    }

    /**
     * Đăng ký chờ k ghế. k không vượt quá một hàng thì phải đợi k ghế liền nhau;
     * k lớn hơn số cột thì vẫn nhận, và sẽ được tách thành nhiều vé khi cấp ghế.
     */
    public void dangKyCho(String maSuat, String tenKhach, int k, long now) {
        SuatChieu s = capNhat(maSuat, now);
        kiemTraTen(tenKhach);
        if (k < 1 || k > s.seatMap.getTotalSeats())      // quá tổng số ghế thì không bao giờ có chỗ, sẽ chặn cả hàng chờ
            throw new IllegalArgumentException("Số ghế phải từ 1 đến " + s.seatMap.getTotalSeats());
        s.hangDoi.enqueue(new YeuCauCho(tenKhach, k, now));
        xuLyHangDoi(s, now);
    }

    public void xuLyHangDoi(SuatChieu suat, long now) {
        while (!suat.hangDoi.isEmpty()) {
            YeuCauCho y = suat.hangDoi.peek();
            MyQueue<VeXemPhim> dsVe = giuChoNguoiCho(suat, y, now);
            if (dsVe == null) break;                    // chưa đủ chỗ: dừng, người sau không được chen
            suat.hangDoi.dequeue();
            StringBuilder maVe = new StringBuilder();
            while (!dsVe.isEmpty()) {
                if (maVe.length() > 0) maVe.append(", ");
                maVe.append(dsVe.dequeue().maVe);
            }
            thongBao.enqueue("Đã cấp ghế cho người chờ " + y.tenKhach + ": " + maVe
                    + " (xác nhận trong 5 phút)");
        }
    }

    /** Giữ ghế cho người đầu hàng chờ. Trả về các vé đã giữ, hoặc null nếu chưa đủ chỗ. */
    private MyQueue<VeXemPhim> giuChoNguoiCho(SuatChieu s, YeuCauCho y, long now) {
        if (y.soGhe <= s.seatMap.getCols()) {           // vừa một hàng: vẫn cần k ghế liền nhau
            VeXemPhim v = giuGhe(s, y.tenKhach, y.soGhe, now);
            if (v == null) return null;
            MyQueue<VeXemPhim> ds = new MyQueue<>();
            ds.enqueue(v);
            return ds;
        }
        if (s.seatMap.getFreeCount() < y.soGhe) return null;   // quá số cột: chỉ cần đủ tổng ghế trống
        return giuNhieuGhe(s, y.tenKhach, y.soGhe, now);       // rồi tách thành nhiều vé
    }

    /**
     * Giữ k ghế: ưu tiên cụm liền nhau lớn nhất, không có thì thử cụm nhỏ hơn.
     * Điều kiện: số ghế trống phải >= k (người gọi đã kiểm tra), nên vòng lặp luôn dừng.
     */
    private MyQueue<VeXemPhim> giuNhieuGhe(SuatChieu s, String tenKhach, int k, long now) {
        MyQueue<VeXemPhim> ketQua = new MyQueue<>();
        int conLai = k;
        while (conLai > 0) {
            int size = Math.min(conLai, s.seatMap.getCols());   // thử cụm lớn nhất trước
            VeXemPhim v = giuGhe(s, tenKhach, size, now);
            while (v == null) {                                  // không có thì thử cụm nhỏ hơn
                size--;
                v = giuGhe(s, tenKhach, size, now);
            }
            ketQua.enqueue(v);
            conLai -= size;
        }
        return ketQua;
    }

    private VeXemPhim giuGhe(SuatChieu s, String tenKhach, int k, long now) {
        int[] p = s.seatMap.findBestBlock(k);
        if (p == null) return null;
        s.seatMap.hold(p[0], p[1], k, now);
        String ma = String.format("V%06d", ++soVe);
        VeXemPhim v = new VeXemPhim(ma, s.maSuat, tenKhach, p[0], p[1], k, HELD, now);
        veTable.put(ma, v);
        dangGiu.get(s.maSuat).enqueue(v);
        return v;
    }

    private void kiemTraTen(String tenKhach) {
        if (tenKhach == null || tenKhach.trim().isEmpty())
            throw new IllegalArgumentException("Tên khách không được trống");
    }

    private void kiemTra(SuatChieu s, String tenKhach, int k) {
        kiemTraTen(tenKhach);
        if (k < 1 || k > s.seatMap.getCols())
            throw new IllegalArgumentException("Số ghế phải từ 1 đến " + s.seatMap.getCols());
    }

    /** Thống kê tỉ lệ lấp đầy của một suất chiếu. */
    public String thongKe(String maSuat, long now) {
        SuatChieu s = capNhat(maSuat, now);
        return String.format("Suất %s (%s): đã đặt %d/%d ghế, lấp đầy %.1f%%, đang chờ %d người.",
                s.maSuat, s.tenPhim, s.seatMap.getBookedCount(), s.seatMap.getTotalSeats(),
                s.seatMap.getFillRate() * 100, s.hangDoi.size());
    }

    public String layThongBao() { return thongBao.dequeue(); }
}