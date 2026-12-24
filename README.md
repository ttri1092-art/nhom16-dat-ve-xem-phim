# Hệ thống đặt vé xem phim

- **Môn học:** Cấu trúc dữ liệu và giải thuật – Đồ án cuối kỳ
- **Lớp:** 01
- **Nhóm:** 16
- **Đề tài:** 10 – Hệ thống đặt vé xem phim
- **Ngôn ngữ:** Java (JDK 17 trở lên)

## Thành viên

| STT | MSSV | Họ và tên | Phần phụ trách |
|---|---|---|---|
| 1 | 25162124 | Trần Minh Tri | Sơ đồ ghế (mảng 2 chiều), tìm cụm ghế gần tâm phòng |
| 2 | 25162037 | Đỗ Huy Hoàng | Bảng băm tự cài đặt (`MyHashTable`, `Node`), tra cứu vé theo mã |
| 3 | 25162038 | Nguyễn Huỳnh Thế Hoàng | Hàng đợi tự cài đặt (`MyQueue`), luồng nghiệp vụ (`BookingService`), giao diện dòng lệnh (`Main`) |
| 4 | 22110125 | Đặng Thái Dương | Đo thực nghiệm (`Benchmark`), báo cáo, slide |

## Mô tả

Chương trình quản lý đặt vé xem phim trên giao diện dòng lệnh (console):

- Sơ đồ ghế của mỗi suất chiếu là **mảng 2 chiều**, mỗi ghế có trạng thái trống / đang giữ / đã đặt.
- **Tìm k ghế liền kề** còn trống gần tâm phòng nhất.
- **Đặt vé, xác nhận, hủy vé, tra cứu vé theo mã** bằng **bảng băm** tự cài đặt.
- **Hàng đợi chờ**: khi có người hủy vé, người đứng đầu hàng đợi được tự động xếp ghế.
- **Nâng cao:** nhiều suất chiếu, giữ ghế tạm thời 5 phút (hết hạn tự nhả), thống kê tỷ lệ lấp đầy từng suất.

### Cấu trúc dữ liệu chính (tự cài đặt, không dùng `java.util`)

| Cấu trúc | Class | Dùng cho |
|---|---|---|
| Mảng 2 chiều | `SeatMap`, `Seat` | Sơ đồ ghế |
| Bảng băm (chaining) | `MyHashTable`, `Node` | Tra cứu vé, suất chiếu, vé đang giữ theo mã |
| Hàng đợi (mảng vòng) | `MyQueue` | Danh sách chờ, hàng thông báo |

`java.util` chỉ dùng ở phần phụ trợ (`Benchmark`: sinh dữ liệu ngẫu nhiên và làm mốc so sánh với `ArrayList`).

## Cấu trúc thư mục

```
nhom16-dat-ve-xem-phim/
├── src/
│   ├── Main.java         Giao diện dòng lệnh (menu)
│   ├── ds/               Cấu trúc dữ liệu tự cài đặt: MyHashTable, MyQueue, Node
│   ├── model/            Seat, SeatMap, SuatChieu, VeXemPhim, YeuCauCho
│   ├── service/          BookingService (luồng nghiệp vụ)
│   └── bench/            Benchmark (đo thực nghiệm)
├── data/
│   └── suat_chieu.txt    Dữ liệu mẫu các suất chiếu
├── report/               Báo cáo (.docx) và slide (.pptx)
└── README.md
```

## Yêu cầu

- JDK 17 trở lên (đã chạy thử với JDK 20). Kiểm tra bằng lệnh `java -version` và `javac -version`.

## Biên dịch

Chạy tại thư mục gốc của dự án.

**Windows (PowerShell):**

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

**Linux / macOS:**

```bash
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
```

## Chạy chương trình

Chạy tại thư mục gốc của dự án (để chương trình tìm thấy `data/suat_chieu.txt`).

**Windows (PowerShell):**

```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out Main
```

**Linux / macOS:**

```bash
java -Dfile.encoding=UTF-8 -cp out Main
```

Muốn dùng file dữ liệu khác, truyền đường dẫn làm tham số:

```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out Main data/suat_chieu.txt
```

Nếu dùng IntelliJ IDEA: đánh dấu thư mục `src` là *Sources Root*, đặt *Working directory* của cấu hình chạy là thư mục gốc dự án, rồi chạy `Main`.

## Dữ liệu mẫu

File `data/suat_chieu.txt`, mỗi dòng một suất chiếu, các trường cách nhau bằng dấu `;`:

```
maSuat;tenPhim;soHang;soCot
```

Nội dung file mẫu (10 suất chiếu):

```
S1;Conan;6;6
S2;Doraemon;6;10
S3;Avengers;8;12
S4;Phim nho de demo hang cho;2;4
S5;Spider-Man;7;10
S6;Frozen;6;8
S7;Kung Fu Panda;5;9
S8;Batman;8;10
S9;Toy Story;6;12
S10;Inside Out;5;10
```

Dòng sai định dạng sẽ bị bỏ qua. Suất `S4` (2 hàng × 4 cột, 8 ghế) rất nhỏ nên dễ đặt đầy để thử chức năng hàng chờ.

## Cách sử dụng

Sau khi chạy, chương trình hiển thị menu:

| Lựa chọn | Chức năng |
|---|---|
| 1 | Xem sơ đồ ghế của một suất (`.` trống, `H` đang giữ, `X` đã đặt) |
| 2 | Đặt vé (chọn suất, nhập tên và số ghế; hệ thống chọn ghế gần tâm nhất và giữ 5 phút) |
| 3 | Xác nhận thanh toán vé đang giữ |
| 4 | Hủy vé (nếu có người chờ, ghế được tự động xếp cho người đầu hàng đợi) |
| 5 | Đăng ký vào hàng chờ khi suất hết ghế |
| 6 | Tra cứu vé theo mã (ví dụ `V000001`) |
| 7 | Tua thời gian thêm một số phút (để thử giữ ghế hết hạn mà không phải chờ thật) |
| 8 | Thống kê tỷ lệ lấp đầy các suất |
| 0 | Thoát |

### Kịch bản demo gợi ý

1. Chọn `1`, nhập `S4` để xem sơ đồ phòng nhỏ.
2. Chọn `2`, đặt 2 ghế cho suất `S4`, quay lại `1` để thấy ghế `H` ở gần tâm.
3. Chọn `3`, nhập mã vé để xác nhận, ghế chuyển sang `X`.
4. Đặt đến khi phòng đầy, chọn `5` để đăng ký chờ.
5. Chọn `4` hủy một vé, kiểm tra người chờ được xếp ghế tự động (qua thông báo và mục `6`).
6. Chọn `7` tua 6 phút để thấy vé giữ quá 5 phút tự hết hạn.
7. Chọn `8` xem thống kê tỷ lệ lấp đầy.

## Đo thực nghiệm

```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out bench.Benchmark
```

`Benchmark` kiểm tra tính đúng trước, sau đó đo thời gian trung vị của nhiều lần chạy và ghi kết quả ra hai file `benchmark.csv` (bảng băm, hàng đợi so với duyệt tuần tự và `ArrayList`) và `seatmap.csv` (tìm cụm ghế theo kích thước phòng). Kết quả và phân tích nằm trong báo cáo, mục 4.

## Tài liệu

Báo cáo (.docx) và slide (.pptx) nằm trong thư mục `report/`.

## Khai báo sử dụng AI

Nhóm có sử dụng các công cụ AI (Claude, Gemini, ChatGPT) để hỗ trợ giải thích, rà soát và soạn tài liệu. Nội dung chi tiết nằm ở mục 6 của báo cáo.
