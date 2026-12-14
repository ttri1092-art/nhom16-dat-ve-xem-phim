package model;

/** Yêu cầu trong danh sách chờ. Người phụ trách: Thế Hoàng. */
public class YeuCauCho {
    public String tenKhach;
    public int soGhe;
    public long thoiDiemDangKy;

    public YeuCauCho(String tenKhach, int soGhe, long thoiDiemDangKy) {
        this.tenKhach = tenKhach;
        this.soGhe = soGhe;
        this.thoiDiemDangKy = thoiDiemDangKy;
    }
}
