import model.SeatMap;

public class SeatMapTest {
    static void thu(int rows, int cols) {
        System.out.println("Phong " + rows + "x" + cols);
        SeatMap m = new SeatMap(rows, cols);
        long now = 0;

        m.hold(0, 0, 2, now);                 // giữ 2 ghế đầu hàng 0
        m.hold(rows - 1, cols - 2, 2, now);   // giữ 2 ghế cuối hàng cuối
        m.confirm(0, 0, 2);                   // xác nhận cụm đầu
        m.print();
        System.out.println("So ghe da dat (mong doi 2): " + m.getBookedCount());

        m.release(0, 0, 2);                   // hủy cụm đã đặt
        m.release(rows - 1, cols - 2, 2);     // hủy cụm đang giữ
        m.print();
        System.out.println("So ghe da dat (mong doi 0): " + m.getBookedCount());
        System.out.println();
    }

    public static void main(String[] args) {
        thu(5, 8);
        thu(3, 5);
        thu(10, 12);
    }
}
