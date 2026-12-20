package model;

import ds.MyQueue;

/** Suất chiếu: sơ đồ ghế và danh sách chờ riêng. Người phụ trách: Huy Hoàng. */
public class SuatChieu {
    public String maSuat, tenPhim;
    public SeatMap seatMap;
    public MyQueue<YeuCauCho> hangDoi = new MyQueue<>();

    public SuatChieu(String maSuat, String tenPhim, int rows, int cols) {
        this.maSuat = maSuat;
        this.tenPhim = tenPhim;
        this.seatMap = new SeatMap(rows, cols);
    }
}

