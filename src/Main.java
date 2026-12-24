import java.io.*;
import java.nio.charset.StandardCharsets;
import ds.MyQueue;
import model.*;
import service.BookingService;

public class Main {
    private static final BufferedReader in =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    private static final BookingService dv = new BookingService();
    private static final StringBuilder dsSuat = new StringBuilder();
    private static long lech = 0;   // số mili giây đã "tua" để demo hết hạn

    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));   // in tiếng Việt đúng font
        docDuLieu(args.length > 0 ? args[0] : "data/suat_chieu.txt");
        if (dsSuat.length() == 0) {
            System.out.println("Chưa có suất chiếu nào, kiểm tra lại file dữ liệu.");
            return;
        }
        while (true) {
            System.out.println("\n1.Sơ đồ  2.Đặt vé  3.Xác nhận  4.Hủy  5.Đăng ký chờ  6.Tra vé  7.Tua phút  8.Thống kê  0.Thoát");
            try {
                String chon = hoi("Chọn");
                if (chon.equals("0")) break;
                xuLy(chon, System.currentTimeMillis() + lech);
            } catch (EOFException e) {
                break;
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: cần nhập số nguyên.");
            } catch (IllegalArgumentException e) {
                System.out.println("Lỗi: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println("Chưa đặt được: " + e.getMessage());
            }
            String t = dv.layThongBao();
            while (t != null) {
                System.out.println(">> " + t);
                t = dv.layThongBao();
            }
        }
    }

    private static void xuLy(String chon, long now) throws IOException {
        switch (chon) {
            case "1": {
                SuatChieu s = dv.capNhat(hoiSuat(), now);
                System.out.println(s.tenPhim);
                s.seatMap.printSeatMap();
                System.out.printf("Đã đặt: %d, lấp đầy %.0f%%, đang chờ: %d%n",
                        s.seatMap.getBookedCount(), s.seatMap.getFillRate() * 100, s.hangDoi.size());
                break;
            }
            case "2": {
                String maSuat = hoiSuat();
                String ten = hoi("Tên");
                int k = Integer.parseInt(hoi("Số ghế"));
                MyQueue<VeXemPhim> dsVe = dv.datVeTach(maSuat, ten, k, now);
                while (!dsVe.isEmpty()) {
                    System.out.println("Đang giữ (xác nhận trong 5 phút): " + moTa(dsVe.dequeue()));
                }
                break;
            }
            case "3":
                System.out.println(dv.xacNhanVe(hoi("Mã vé").toUpperCase(), now) ? "Xác nhận thành công."
                        : "Không xác nhận được (sai mã, hết hạn, đã hủy hoặc đã xác nhận).");
                break;
            case "4":
                System.out.println(dv.huyVe(hoi("Mã vé").toUpperCase(), now) ? "Đã hủy vé."
                        : "Không hủy được (sai mã hoặc vé không còn hiệu lực).");
                break;
            case "5":
                dv.dangKyCho(hoiSuat(), hoi("Tên"), Integer.parseInt(hoi("Số ghế")), now);
                System.out.println("Đã nhận đăng ký.");
                break;
            case "6": {
                VeXemPhim v = dv.timVe(hoi("Mã vé").toUpperCase(), now);
                System.out.println(v != null ? moTa(v) : "Không tìm thấy vé.");
                break;
            }
            case "7": {
                int phut = Integer.parseInt(hoi("Số phút"));
                if (phut < 0) throw new IllegalArgumentException("Không tua ngược thời gian");
                lech += phut * 60_000L;
                System.out.println("Đã tua " + phut + " phút.");
                break;
            }
            case "8":
                System.out.println(dv.thongKe(hoiSuat(), now));
                break;
            default:
                System.out.println("Lựa chọn không hợp lệ.");
        }
    }

    private static String moTa(VeXemPhim v) {
        return v.maVe + " | " + v.maSuat + " | " + v.tenKhach + " | hàng " + v.hang + ", cột "
                + v.cotBatDau + "-" + (v.cotBatDau + v.soGhe - 1) + " | " + v.trangThai;
    }

    private static String hoi(String nhan) throws IOException {
        System.out.print(nhan + ": ");
        String s = in.readLine();
        if (s == null) throw new EOFException();
        return s.trim();
    }

    private static String hoiSuat() throws IOException {
        System.out.print(dsSuat);
        return hoi("Mã suất").toUpperCase();
    }

    /** Mỗi dòng: maSuat;tenPhim;soHang;soCot. Dòng sai được bỏ qua. */
    private static void docDuLieu(String file) {
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            for (String dong; (dong = r.readLine()) != null; ) {
                String[] p = dong.split(";");
                try {
                    int hang = Integer.parseInt(p[2].trim()), cot = Integer.parseInt(p[3].trim());
                    if (hang < 1 || cot < 1) throw new IllegalArgumentException();
                    String ma = p[0].trim().toUpperCase();
                    dv.themSuat(new SuatChieu(ma, p[1].trim(), hang, cot));
                    dsSuat.append("  ").append(ma).append(" - ").append(p[1].trim()).append('\n');
                } catch (RuntimeException e) {
                    System.out.println("Bỏ qua dòng sai: " + dong);
                }
            }
        } catch (IOException e) {
            System.out.println("Không đọc được file " + file);
        }
    }
}