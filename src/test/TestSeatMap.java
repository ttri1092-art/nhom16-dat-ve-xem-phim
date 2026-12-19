package test;
import model.SeatMap;
public class TestSeatMap {
    public static void main(String[] args) {
        SeatMap m = new SeatMap(5, 8);
        m.hold(2,4,3,0);
        m.confirm(2,4,3);
        m.hold(4,3,2,0);
        m.printSeatMap();
        System.out.println("Số ghê đã booked: " + m.getBookedCount() + " ghế");


        m.releaseExpired(3000001);
        m.release(2,4,3);
        m.printSeatMap();
        System.out.println("Số ghê đã booked: " + m.getBookedCount() + " ghế");
    }
}