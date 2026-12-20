# ỨNG DỤNG DANH BẠ CỰU SINH VIÊN

## 1. Giới thiệu

Ứng dụng danh bạ cựu sinh viên được xây dựng nhằm
hỗ trợ quản lý thông tin liên lạc, lớp học và nơi
công tác của các cựu sinh viên.

Ứng dụng được phát triển trên nền tảng Android,
sử dụng ngôn ngữ Java, giao diện XML và cơ sở
dữ liệu SQLite để lưu trữ thông tin trên thiết bị.

## 2. Công nghệ sử dụng

- Môi trường phát triển: Android Studio.
- Ngôn ngữ lập trình: Java 11.
- Thiết kế giao diện: XML.
- Cơ sở dữ liệu: SQLite.
- Hiển thị danh sách: RecyclerView.
- Thành phần giao diện: Material Components.
- Công cụ biên dịch: Gradle.
- Quản lý mã nguồn: Git và GitHub.

## 3. Yêu cầu môi trường

| Thành phần | Yêu cầu |
|---|---|
| Android Studio | Phiên bản tương thích với Gradle của dự án |
| Android Compile SDK | API 37 |
| Android Target SDK | API 37 |
| Android Minimum SDK | API 24 |
| Java source compatibility | Java 11 |
| Java target compatibility | Java 11 |
| Thiết bị chạy | Máy ảo hoặc điện thoại Android API 24 trở lên |

Sử dụng Gradle Wrapper có sẵn trong dự án.
Gradle JDK nên sử dụng phiên bản tương thích
do Android Studio đề xuất.

## 4. Hướng dẫn cài đặt và chạy ứng dụng

### Bước 1: Tải mã nguồn

Mở Terminal hoặc Git Bash và thực hiện:

```bash
git clone https://github.com/vuhp123121-max/Contact-list-app.git
cd Contact-list-app
```

Đối với phiên bản đang phát triển trên nhánh feature/EDIT:

```bash
git switch feature/EDIT
```

### Bước 2: Mở dự án

- Khởi động Android Studio.
- Chọn Open.
- Chọn thư mục Contact-list-app.
- Chờ Android Studio đồng bộ Gradle.
- Cài đặt Android SDK API 37 nếu được yêu cầu.

Không sao chép file local.properties từ máy tính
khác vì đường dẫn Android SDK có thể khác nhau.

### Bước 3: Chuẩn bị thiết bị

Có thể sử dụng một trong hai phương án:

- Máy ảo Android được tạo bằng Device Manager.
- Điện thoại Android đã bật USB Debugging.

Nếu sử dụng máy ảo trên Windows, cần bật
tính năng ảo hóa phù hợp với cấu hình máy.

### Bước 4: Biên dịch ứng dụng

Trên Windows, mở Terminal tại thư mục dự án:

```powershell
.\gradlew.bat assembleDebug
```

Nếu biên dịch thành công, Terminal sẽ hiển thị:

```text
BUILD SUCCESSFUL
```

File APK debug được tạo tại:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Bước 5: Chạy ứng dụng

- Chọn thiết bị Android đã kết nối.
- Chọn cấu hình app trên Android Studio.
- Nhấn Run hoặc tổ hợp phím Shift + F10.
- Chờ ứng dụng được cài đặt và khởi động.

## 5. Các chức năng của ứng dụng

- Hiển thị danh sách cựu sinh viên.
- Xem thông tin chi tiết của từng liên hệ.
- Thêm cựu sinh viên mới.
- Chỉnh sửa thông tin liên hệ.
- Xóa từng liên hệ.
- Xóa toàn bộ liên hệ sau khi xác nhận.
- Tìm kiếm theo họ tên, số điện thoại và email.
- Mở ứng dụng quay số điện thoại.
- Lưu trữ dữ liệu bằng SQLite.
- Hiển thị thời gian tạo và cập nhật liên hệ.
- Khởi tạo dữ liệu mẫu phục vụ kiểm thử.

## 6. Cấu trúc mã nguồn

```text
Contact-list-app/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/danhbcusinhvin/
│   │       │   ├── AddEditContact.java
│   │       │   ├── Contact.java
│   │       │   ├── ContactAdapter.java
│   │       │   ├── ContactDatabaseHelper.java
│   │       │   ├── ContactDetails.java
│   │       │   ├── ContactRepository.java
│   │       │   └── MainActivity.java
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   ├── drawable/
│   │       │   ├── menu/
│   │       │   └── values/
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

## 7. Giải thích các file Java

### 7.1. MainActivity.java

Quản lý màn hình chính của ứng dụng.

Các nhiệm vụ chính:

- Khởi tạo RecyclerView và ContactAdapter.
- Đọc danh sách liên hệ từ ContactRepository.
- Xử lý tìm kiếm.
- Mở màn hình thêm, sửa và xem chi tiết.
- Tiếp nhận dữ liệu trả về từ các Activity.
- Yêu cầu Repository thêm, sửa hoặc xóa dữ liệu.
- Cập nhật danh sách sau mỗi thao tác.

### 7.2. Contact.java

Lớp mô hình dữ liệu đại diện cho một cựu sinh viên.

Các thông tin gồm:

- Mã định danh sinh viên.
- Họ và tên.
- Mã lớp và tên lớp.
- Số điện thoại.
- Email.
- Nơi công tác.
- Ghi chú.
- Thời gian tạo và cập nhật.

### 7.3. ContactAdapter.java

Kết nối danh sách đối tượng Contact với RecyclerView.

Adapter có nhiệm vụ tạo giao diện từng liên hệ,
hiển thị dữ liệu và chuyển tiếp các sự kiện xem,
sửa, xóa, gọi điện về MainActivity.

### 7.4. AddEditContact.java

Quản lý màn hình thêm và chỉnh sửa liên hệ.

Các nhiệm vụ chính:

- Nhận thông tin liên hệ hiện tại khi chỉnh sửa.
- Thu thập dữ liệu từ các ô nhập liệu.
- Kiểm tra trường họ tên bắt buộc.
- Ghi nhận thời gian cập nhật.
- Trả dữ liệu về Activity gọi thông qua Intent.

### 7.5. ContactDetails.java

Quản lý màn hình chi tiết cựu sinh viên.

Nhận thông tin qua Intent và hiển thị dữ liệu
bằng các TextView tương ứng.

Cung cấp thao tác chỉnh sửa và xác nhận xóa liên hệ.

### 7.6. ContactDatabaseHelper.java

Kế thừa SQLiteOpenHelper để quản lý cơ sở dữ liệu.

Các nhiệm vụ chính:

- Khởi tạo database.
- Tạo các bảng dữ liệu.
- Thiết lập khóa chính và khóa ngoại.
- Kiểm tra cấu trúc bảng.
- Bổ sung các cột còn thiếu khi nâng cấp database.
- Hỗ trợ tương thích với cấu trúc dữ liệu cũ.

### 7.7. ContactRepository.java

Lớp thực hiện các thao tác truy xuất SQLite.

| Phương thức | Chức năng |
|---|---|
| getAllContacts() | Lấy toàn bộ danh sách liên hệ |
| getContact(id) | Tìm liên hệ theo mã định danh |
| insert(contact) | Thêm liên hệ mới |
| update(contact) | Cập nhật liên hệ |
| delete(id) | Xóa liên hệ theo mã định danh |
| deleteAll() | Xóa toàn bộ liên hệ |
| insertSampleContacts() | Thêm 40 liên hệ mẫu |
| close() | Đóng kết nối cơ sở dữ liệu |

Repository sử dụng ContentValues để ghi dữ liệu,
Cursor để đọc kết quả truy vấn và điều kiện
truy vấn có tham số để xác định bản ghi.

## 8. Giải thích các file giao diện XML

| File | Chức năng |
|---|---|
| activity_main.xml | Giao diện danh sách cựu sinh viên |
| activity_add_edit_contact.xml | Giao diện nhập và chỉnh sửa thông tin |
| activity_contact_details.xml | Giao diện thông tin chi tiết |
| row_contact_item.xml | Giao diện từng phần tử trong RecyclerView |

Các thư mục tài nguyên:

- drawable: chứa biểu tượng và hình nền.
- menu: chứa các menu chức năng.
- values: quản lý văn bản, màu sắc và giao diện.

## 9. Thiết kế cơ sở dữ liệu

Tên database:

```text
ContatDatabaseHelper.db
```

Phiên bản database hiện tại: 3.

### 9.1. Bảng Lop

Lưu thông tin lớp học và khoa đào tạo.

| Tên cột | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| CLASS_ID | INTEGER | Khóa chính tự tăng |
| TenLop | TEXT | Tên lớp |
| Course_Year | INTEGER | Năm khóa học |
| Department | TEXT | Khoa hoặc ngành đào tạo |

### 9.2. Bảng CuuSinhVien

Lưu thông tin liên lạc của cựu sinh viên.

| Tên cột | Kiểu dữ liệu | Ý nghĩa |
|---|---|---|
| MSV | INTEGER | Khóa chính tự tăng |
| HoTen | TEXT | Họ và tên |
| CLASS_ID | INTEGER | Khóa ngoại tham chiếu bảng Lop |
| CLASS_CODE | TEXT | Mã lớp dạng chữ và số |
| PHONE | TEXT | Số điện thoại |
| email | TEXT | Địa chỉ email |
| WORK_PLACE | TEXT | Nơi công tác |
| NOTE | TEXT | Ghi chú |
| ADD_TIME | TEXT | Thời gian tạo |
| UPDATE_TIME | TEXT | Thời gian cập nhật |

### 9.3. Quan hệ giữa các bảng

Bảng Lop và CuuSinhVien có quan hệ một - nhiều
thông qua cột CLASS_ID.

Phiên bản 3 bổ sung CLASS_CODE để lưu mã lớp
dạng chữ và số, đồng thời giữ lại CLASS_ID
nhằm tương thích với cấu trúc database cũ.

Các liên hệ được thêm hoặc cập nhật qua Repository
lưu mã lớp vào CLASS_CODE và đặt CLASS_ID thành NULL.

Do đó, không phải mọi liên hệ đều có liên kết
khóa ngoại với một bản ghi trong bảng Lop.

## 10. Luồng hoạt động của ứng dụng

### Hiển thị danh sách

```text
MainActivity
&#x20;    |
ContactRepository.getAllContacts()
&#x20;    |
SQLite Database
&#x20;    |
Danh sách Contact
&#x20;    |
ContactAdapter
&#x20;    |
RecyclerView
```

### Thêm hoặc cập nhật liên hệ

```text
Người dùng nhập thông tin
&#x20;    |
AddEditContact
&#x20;    |
Intent trả dữ liệu
&#x20;    |
MainActivity
&#x20;    |
ContactRepository.insert() / update()
&#x20;    |
SQLite
&#x20;    |
Cập nhật danh sách
```

### Xóa liên hệ

Người dùng chọn xóa liên hệ và xác nhận.
MainActivity gọi ContactRepository.delete()
theo mã định danh của liên hệ.

Sau đó danh sách được đọc lại từ SQLite
và cập nhật trên RecyclerView.

## 11. Dữ liệu mẫu

Ứng dụng có chức năng khởi tạo 40 liên hệ giả lập
phục vụ kiểm thử.

Dữ liệu mẫu sử dụng bốn mã lớp:

- CNTT-K45.
- QTKD-K44.
- KT-K43.
- NN-K45.

Tên liên hệ được tạo theo dạng
"Cựu sinh viên mẫu 01" đến "Cựu sinh viên mẫu 40".

Ứng dụng sử dụng SharedPreferences với khóa
sample_contacts_inserted_v1 để ghi nhận việc
đã thực hiện khởi tạo dữ liệu mẫu.

Trên một bản cài đặt mới, ứng dụng sẽ thực hiện
thêm 40 liên hệ mẫu trong lần khởi động đầu tiên.

Dữ liệu giả lập không đại diện cho thông tin
cá nhân của những người có thật.

## 12. Hướng dẫn kiểm thử

| Chức năng | Thao tác kiểm thử | Kết quả mong đợi |
|---|---|---|
| Khởi động | Chạy ứng dụng | Hiển thị màn hình chính |
| Dữ liệu mẫu | Chạy trên bản cài đặt mới | Hiển thị 40 liên hệ mẫu |
| Thêm | Nhấn dấu cộng và nhập thông tin | Liên hệ xuất hiện trong danh sách |
| Xem chi tiết | Chọn một liên hệ | Hiển thị thông tin tương ứng |
| Sửa | Chỉnh sửa và lưu thông tin | Dữ liệu được cập nhật |
| Xóa | Chọn xóa và xác nhận | Liên hệ bị loại khỏi danh sách |
| Tìm kiếm | Nhập họ tên hoặc email | Hiển thị kết quả phù hợp |
| Lưu trữ | Đóng và mở lại ứng dụng | Dữ liệu đã lưu được giữ lại |

Có thể chạy kiểm thử Android nếu dự án có
các bài kiểm thử phù hợp và thiết bị đã kết nối:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Không thực hiện xóa toàn bộ liên hệ trên dữ liệu
thật trong quá trình kiểm thử.

## 13. Phạm vi và hướng hoàn thiện

Phiên bản hiện tại đã triển khai cấu trúc lưu trữ
SQLite và các phương thức CRUD cho liên hệ.

Các nội dung cần tiếp tục rà soát:

- Kiểm thử đầy đủ CRUD trên thiết bị Android.
- Bổ sung tìm kiếm theo mã lớp.
- Hoàn thiện quan hệ giữa mã lớp và bảng Lop.
- Đối chiếu cấu trúc hai bảng hiện tại với yêu cầu
&#x20; ba bảng của đề tài.
- Kiểm tra tính hợp lệ của số điện thoại và email.

## 14. Tài liệu sơ đồ cơ sở dữ liệu ban đầu

<img width="542" alt="Sơ đồ cơ sở dữ liệu ban đầu" src="https://github.com/user-attachments/assets/7416eb76-b318-40d3-b6d0-c7e0cf0f53a7" />

Lưu ý: Đây là sơ đồ thiết kế ban đầu.
Cơ sở dữ liệu phiên bản 3 đã bổ sung CLASS_CODE.

---

Ứng dụng được xây dựng phục vụ bài tập lớn môn
Lập trình thiết bị di động.
