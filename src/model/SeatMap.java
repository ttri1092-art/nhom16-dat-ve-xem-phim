package model;

public class SeatMap {
    public static final int FREE = 0, HELD = 1, BOOKED = 2;
    public static final long HOLD_MS = 5 * 60 * 1000;
    public static final double HE_SO_HANG = 2.0;         // lệch hàng "nặng" gấp đôi lệch cột: ưu tiên ngồi hàng giữa

    private int rows, cols;
    private Seat[][] seats;
    private int bookedCount = 0;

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

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getTotalSeats() {
        return rows * cols;
    }

    public String render() {
        StringBuilder sb = new StringBuilder("----SƠ ĐỒ GHẾ----\n");
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int state = seats[r][c].trangThai;
                sb.append(state == FREE ? ". " : state == HELD ? "H " : "X ");
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public void printSeatMap() {
        System.out.print(render());
    }

    public void hold(int r, int c, int k, long now) {
        for (int j = 0; j < k; j++) {
            seats[r][c + j].trangThai = HELD;
            seats[r][c + j].expireTime = now + HOLD_MS;
        }
    }

    public void confirm(int r, int c, int k) {
        for (int j = 0; j < k; j++) {
            if (seats[r][c + j].trangThai == HELD) {
                seats[r][c + j].trangThai = BOOKED;
                bookedCount++;
            }
        }
    }

    public void release(int r, int c, int k) {
        for (int j = 0; j < k; j++) {
            if (seats[r][c + j].trangThai == BOOKED) {
                bookedCount--;
            }
            seats[r][c + j].trangThai = FREE;
            seats[r][c + j].expireTime = 0;
        }
    }

    public int getFreeCount() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (seats[r][c].trangThai == FREE) count++;
            }
        }
        return count;
    }

    public int getBookedCount() {
        return bookedCount;
    }

    public double getFillRate() {
        return (double) bookedCount / (rows * cols);
    }

    public int releaseExpired(long now) {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (seats[r][c].trangThai == HELD && now >= seats[r][c].expireTime) {
                    seats[r][c].trangThai = FREE;
                    seats[r][c].expireTime = 0;
                    count++;
                }
            }
        }
        return count;
    }


    public int[] findBestBlock(int k) {
        if (k <= 0 || k > cols) return null;

        double tamHang = (rows - 1) / 2.0;
        double tamCot = (cols - 1) / 2.0;

        int[] best = null;
        double bestDist = 1000000;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c + k <= cols; c++) {
                boolean trongHet = true;
                for (int j = 0; j < k; j++) {
                    if (seats[r][c + j].trangThai != FREE) {
                        trongHet = false;
                        break;
                    }
                }
                if (trongHet) {
                    double tamCum = c + (k - 1) / 2.0;
                    double dist = Math.abs(tamCum - tamCot) + HE_SO_HANG * Math.abs(r - tamHang);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = new int[]{r, c};
                    }
                }
            }
        }
        return best;
    }
}
