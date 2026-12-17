package model;

public class VeXemPhim {
    public String maVe, maSuat, tenKhach;
    public int hang, cotBatDau, soGhe;
    public String trangThai; // HELD, PAID, CANCELLED
    public long thoiDiemTao;

    public VeXemPhim(String maVe, String maSuat,
                     String tenKhach, int hang,
                     int cotBatDau, int soGhe,
                     String trangThai, long thoiDiemTao) {

        this.maVe = maVe;
        this.maSuat = maSuat;
        this.tenKhach = tenKhach;
        this.hang = hang;
        this.cotBatDau = cotBatDau;
        this.soGhe = soGhe;
        this.trangThai = trangThai;
        this.thoiDiemTao = thoiDiemTao;
    }
}
