package model;

/** Sơ đồ ghế (mảng 2 chiều). Người phụ trách: Trí. */
public class SeatMap {
    public static final int FREE = 0, HELD = 1, BOOKED = 2;
    public static final long HOLD_MS = 5 * 60 * 1000;

    public SeatMap(int rows, int cols) { }
    /** Trả về {hang, cotBatDau} của cụm k ghế trống liền nhau gần giữa nhất, hoặc null. */
    public int[] findBestBlock(int k) { return null; /* TODO */ }
    public void hold(int r, int c, int k, long now) { /* TODO */ }
    public void confirm(int r, int c, int k) { /* TODO */ }
    public void release(int r, int c, int k) { /* TODO */ }
    /** Giải phóng ghế HELD đã hết hạn (now >= expireTime); trả về số ghế đã giải phóng. */
    public int releaseExpired(long now) { return 0; /* TODO */ }
    public int getBookedCount() { return 0; /* TODO */ }
    public double getFillRate() { return 0; /* TODO */ }
    public void print() { /* TODO: '.' trống, 'H' đang giữ, 'X' đã đặt */ }
}
