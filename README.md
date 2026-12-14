# Nhóm 16 - Đề tài 10: Hệ thống đặt vé xem phim

Cấu trúc dữ liệu tự cài đặt: Mảng 2 chiều (sơ đồ ghế), Bảng băm (vé, suất chiếu), Hàng đợi (danh sách chờ).

## Biên dịch và chạy

Linux/macOS/Git Bash:
```
javac -d out $(find src -name "*.java")
java -cp out Main
```
Windows (cmd):
```
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out Main
```

## Cấu trúc
- `src/ds`: MyHashTable, MyQueue
- `src/model`: Seat, SeatMap, VeXemPhim, SuatChieu, YeuCauCho
- `src/service`: BookingService
- `src/bench`: Benchmark (đo thực nghiệm)
- `data`: dữ liệu mẫu
- `test`: test

## Phân công
- Trần Minh Trí: SeatMap
- Đỗ Huy Hoàng: MyHashTable, VeXemPhim, SuatChieu
- Nguyễn Thế Hoàng: MyQueue, BookingService, Main
- Đặng Thái Dương: Benchmark, báo cáo, slide
