<img width="542" height="223" alt="image" src="https://github.com/user-attachments/assets/7416eb76-b318-40d3-b6d0-c7e0cf0f53a7" />
ảnh database

# ỨNG DỤNG DANH BẠ CỰU SINH VIÊN

## 1. Giới thiệu

Ứng dụng danh bạ cựu sinh viên được xây dựng nhằm quản lý thông tin liên lạc, lớp học và nơi công tác của các cựu sinh viên. Ứng dụng hỗ trợ quản lý danh sách liên hệ và tra cứu thông tin thành viên.

## 2. Công nghệ sử dụng

- Ngôn ngữ lập trình: Java.
- Thiết kế giao diện: XML.
- Môi trường phát triển: Android Studio.
- Cơ sở dữ liệu: SQLite.
- Hiển thị danh sách: RecyclerView.
- Thiết kế giao diện: Material Components.

## 3. Cấu trúc mã nguồn

### MainActivity.java

Quản lý màn hình chính, danh sách liên hệ, sự kiện tìm kiếm, thêm, sửa, xóa và mở màn hình chi tiết cựu sinh viên.

### Contact.java

Lớp mô hình dữ liệu, chứa mã sinh viên, họ tên, mã lớp, tên lớp, số điện thoại, email, nơi công tác, ghi chú và thời gian cập nhật.

### ContactAdapter.java

Kết nối danh sách đối tượng Contact với RecyclerView. Thực hiện ánh xạ dữ liệu lên các thành phần giao diện và chuyển tiếp sự kiện của người dùng về MainActivity.

### ContactDetails.java

Nhận thông tin thông qua Intent và hiển thị dữ liệu chi tiết cựu sinh viên bằng TextView. Hỗ trợ chuyển sang màn hình chỉnh sửa và xác nhận xóa liên hệ.

### AddEditContact.java

Cung cấp giao diện nhập và chỉnh sửa thông tin cựu sinh viên. Kiểm tra trường họ tên bắt buộc, xử lý dữ liệu nhập và trả kết quả về Activity gọi.

### ContactDatabaseHelper.java

Kế thừa SQLiteOpenHelper để khởi tạo, cấu hình và nâng cấp cơ sở dữ liệu SQLite. Quản lý cấu trúc bảng, các cột dữ liệu và quan hệ khóa ngoại.

### ContactRepository.java

Lớp trung gian được xây dựng để quản lý kết nối giữa chương trình và cơ sở dữ liệu SQLite. Phiên bản hiện tại cung cấp các phương thức mở database để đọc, ghi và đóng kết nối.

## 4. Cấu trúc giao diện

- activity_main.xml: Giao diện màn hình chính.
- activity_add_edit_contact.xml: Giao diện thêm và sửa liên hệ.
- activity_contact_details.xml: Giao diện thông tin chi tiết.
- row_contact_item.xml: Giao diện của từng liên hệ trong danh sách.
- strings.xml: Quản lý các chuỗi văn bản.
- res/menu: Quản lý menu chức năng.
- res/drawable: Quản lý biểu tượng và tài nguyên đồ họa.

## 5. Cơ sở dữ liệu

Phiên bản hiện tại sử dụng hai bảng:

### Bảng Lop

| Trường | Ý nghĩa |
|---|---|
| CLASS_ID | Khóa chính của lớp |
| TenLop | Tên lớp |
| Course_Year | Năm khóa học |
| Department | Khoa hoặc ngành đào tạo |

### Bảng CuuSinhVien

| Trường | Ý nghĩa |
|---|---|
| MSV | Khóa chính của cựu sinh viên |
| HoTen | Họ và tên |
| CLASS_ID | Khóa ngoại tham chiếu bảng Lop |
| PHONE | Số điện thoại |
| email | Địa chỉ email |
| WORK_PLACE | Nơi công tác |
| NOTE | Ghi chú |
| ADD_TIME | Thời gian tạo |
| UPDATE_TIME | Thời gian cập nhật |

Quan hệ giữa bảng Lop và CuuSinhVien là quan hệ một – nhiều.

## 6. Luồng hoạt động

1. MainActivity quản lý danh sách các đối tượng Contact.
2. ContactAdapter nhận danh sách và hiển thị thông tin trên RecyclerView.
3. Khi chọn liên hệ, MainActivity truyền dữ liệu qua Intent đến ContactDetails.
4. Khi thêm hoặc chỉnh sửa, AddEditContact nhận dữ liệu nhập từ người dùng và trả kết quả về Activity gọi.
5. MainActivity cập nhật danh sách và yêu cầu ContactAdapter làm mới giao diện.

## 7. Trạng thái phát triển

- Đã xây dựng cấu trúc giao diện và mô hình dữ liệu.
- Đã xây dựng lớp khởi tạo SQLite.
- Đã xây dựng lớp quản lý kết nối cơ sở dữ liệu.
- Cần hoàn thiện việc tích hợp Repository với MainActivity để lưu trữ và truy xuất dữ liệu lâu dài.
- Cần hoàn thiện tìm kiếm theo lớp và đối chiếu cấu trúc cơ sở dữ liệu với yêu cầu ba bảng của đề bài.

## 8. Dữ liệu kiểm thử

Dữ liệu mẫu được sử dụng để kiểm tra khả năng hiển thị, tra cứu và quản lý thông tin cựu sinh viên. Các thông tin cá nhân trong dữ liệu mẫu là dữ liệu giả lập, không đại diện cho cá nhân có thật.