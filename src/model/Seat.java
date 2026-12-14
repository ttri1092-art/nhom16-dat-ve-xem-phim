package model;

/** Một ghế: trạng thái và thời điểm hết hạn giữ ghế. Người phụ trách: Trí. */
public class Seat {
    public int state = SeatMap.FREE;
    public long expireTime = 0;
}
