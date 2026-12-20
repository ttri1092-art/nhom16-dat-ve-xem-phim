package model;

public class SeatMap {
    public static final int FREE = 0, HELD = 1, BOOKED = 2;
    public static final long HOLD_MS = 5 * 60 * 1000;   // 5 phút (mili giây)

    private int rows, cols;
    private Seat[][] seats;
    private int bookedCount = 0;   // đếm số ghế đã đặt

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
/*
    public void printSeatMap() {
        System.out.println("----SƠ ĐỒ GHÊ----");
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (seats[r][c].state == FREE) System.out.print(". ");
                else if (seats[r][c].state == HELD) System.out.print("H ");
                else System.out.print("X ");
            }
            System.out.println();
        }
    }

 */
    public int getCols() {
        return cols;
    }

    public String render() {
        StringBuilder sb = new StringBuilder("----SƠ ĐỒ GHẾ----\n");
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int state = seats[r][c].TrangThai; // hoặc seats[r][c].state nếu dùng bản *_2/*_3
                sb.append(state == FREE ? ". " : state == HELD ? "H " : "X ");
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public void printSeatMap() {
        System.out.print(render());
    }
    //Giữ
    public void hold(int r, int c, int k, long now) {
        for (int j = 0; j < k; j++) {
            seats[r][c + j].TrangThai = HELD;
            seats[r][c + j].expireTime = now + HOLD_MS;
        }
    }

    //Xác nhận
    public void confirm(int r, int c, int k) {
        for (int j = 0; j < k; j++) {
            if (seats[r][c + j].TrangThai == HELD) {
                seats[r][c + j].TrangThai = BOOKED;
                bookedCount++;
            }
        }
    }

    //Hủy ghế
    public void release(int r, int c, int k) {
        for (int j = 0; j < k; j++) {
            if (seats[r][c + j].TrangThai == BOOKED) {
                bookedCount--;
            }
            seats[r][c + j].TrangThai = FREE;
            seats[r][c + j].expireTime = 0;
        }
    }

    public int getBookedCount() {
        return bookedCount;
    }

    public double getFillRate() {
        return (double) bookedCount / (rows * cols);
    }

    // Ghế đang giữ mà đã quá 5 phút thì trả về trống. Trả về số ghế được giải phóng.
    public int releaseExpired(long now) {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (seats[r][c].TrangThai == HELD && now >= seats[r][c].expireTime) {
                    seats[r][c].TrangThai = FREE;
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

        int[] best = null;          // cụm tốt nhất tìm được, ban đầu chưa có
        double bestDist = 1000000;  // khoảng cách nhỏ nhất, ban đầu là số rất lớn

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c + k <= cols; c++) {
                // kiểm tra k ghế từ (r, c) có trống hết không
                boolean trongHet = true;
                for (int j = 0; j < k; j++) {
                    if (seats[r][c + j].TrangThai != FREE) {
                        trongHet = false;
                        break;
                    }
                }
                if (trongHet) {
                    double tamCum = c + (k - 1) / 2.0;
                    double dist = Math.abs(tamCum - tamCot) + Math.abs(r - tamHang);
                    if (dist < bestDist) {      // chỉ lấy khi nhỏ hơn hẳn, nên khi bằng nhau giữ cụm gặp trước
                        bestDist = dist;
                        best = new int[]{r, c};
                    }
                }
            }
        }
        return best;   // null nếu không có cụm nào
    }
}
