package model;

/** Một ghế trong phòng chiếu. */
public class Seat {
    public static final int FREE = 0;    // ghế trống
    public static final int HELD = 1;    // đang giữ
    public static final int BOOKED = 2;  // đã đặt

    public int status = FREE;
    public long expireTime = 0;          // thời điểm hết hạn giữ (mili giây)
}
