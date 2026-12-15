package model;

/** Sơ đồ ghế của một phòng chiếu, dùng mảng 2 chiều. */
public class SeatMap {
    public static final long HOLD_MS = 5 * 60 * 1000;

    private int rows;
    private int cols;
    private Seat[][] seats;
    private int bookedCount = 0;  // số ghế đã đặt (BOOKED)

    public SeatMap(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        seats = new Seat[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                seats[r][c] = new Seat();
            }
        }
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public Seat getSeat(int r, int c) { return seats[r][c]; }

    // Cụm k ghế bắt đầu tại (r, c) có nằm trong phòng không?
    private boolean trongPhong(int r, int c, int k) {
        return k > 0 && r >= 0 && r < rows && c >= 0 && c + k <= cols;
    }

    // Giữ k ghế liền nhau trong 5 phút. Nếu sai vị trí hoặc có ghế không trống thì không làm gì.
    public void hold(int r, int c, int k, long now) {
        if (!trongPhong(r, c, k)) return;
        for (int j = c; j < c + k; j++) {
            if (seats[r][j].status != Seat.FREE) return;
        }
        for (int j = c; j < c + k; j++) {
            seats[r][j].status = Seat.HELD;
            seats[r][j].expireTime = now + HOLD_MS;
        }
    }

    // Chuyển k ghế từ HELD sang BOOKED. Nếu có ghế không phải HELD thì không làm gì.
    public void confirm(int r, int c, int k) {
        if (!trongPhong(r, c, k)) return;
        for (int j = c; j < c + k; j++) {
            if (seats[r][j].status != Seat.HELD) return;
        }
        for (int j = c; j < c + k; j++) {
            seats[r][j].status = Seat.BOOKED;
            seats[r][j].expireTime = 0;
        }
        bookedCount = bookedCount + k;
    }

    // Đưa k ghế về FREE. Ghế nào đang BOOKED thì giảm biến đếm.
    public void release(int r, int c, int k) {
        if (!trongPhong(r, c, k)) return;
        for (int j = c; j < c + k; j++) {
            if (seats[r][j].status == Seat.BOOKED) {
                bookedCount--;
            }
            seats[r][j].status = Seat.FREE;
            seats[r][j].expireTime = 0;
        }
    }

    public int getBookedCount() { return bookedCount; }

    // In sơ đồ: . là trống, H là đang giữ, X là đã đặt
    public void print() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int s = seats[r][c].status;
                if (s == Seat.FREE) {
                    System.out.print(". ");
                } else if (s == Seat.HELD) {
                    System.out.print("H ");
                } else {
                    System.out.print("X ");
                }
            }
            System.out.println();
        }
    }
}