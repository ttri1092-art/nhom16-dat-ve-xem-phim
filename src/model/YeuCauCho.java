package model;

/** Yêu cầu trong danh sách chờ. Người phụ trách: Thế Hoàng. */
public class YeuCauCho {
    public final String tenKhach;
    public final int soGhe;
    public final long thoiDiemDangKy;

    public YeuCauCho(String tenKhach, int soGhe, long thoiDiemDangKy) {
        this.tenKhach = tenKhach;
        this.soGhe = soGhe;
        this.thoiDiemDangKy = thoiDiemDangKy;
    }
}
