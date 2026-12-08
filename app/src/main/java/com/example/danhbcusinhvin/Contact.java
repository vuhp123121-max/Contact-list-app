
package com.example.danhbcusinhvin;

/**
 * Lớp Contact: mô hình dữ liệu cựu sinh viên.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/Contact.java
 *
 * Chức năng:
 * - Lưu trữ thông tin của một cựu sinh viên.
 * - Đại diện cho dữ liệu từ bảng CuuSinhVien trong SQLite.
 *
 * Liên kết với:
 * - MainActivity.java: quản lý danh sách sinh viên.
 * - ContactAdapter.java: hiển thị dữ liệu lên RecyclerView.
 * - ContactRepository.java: dự kiến ánh xạ dữ liệu SQLite.
 */

final class Contact {

    // Khai báo các thuộc tính của cựu sinh viên
    long id;             // Mã định danh sinh viên
    long classID;        // Khóa ngoại liên kết với bảng Lop
    String name;         // Họ và tên
    String className;    // Tên hoặc mã lớp hiển thị
    String phone;        // Số điện thoại
    String email;        // Địa chỉ email
    String workplace;    // Nơi công tác
    String note;         // Ghi chú bổ sung
    String addedTime;    // Thời gian tạo liên hệ
    String updatedTime;  // Thời gian cập nhật liên hệ

    /**
     * Constructor rút gọn.
     * Dùng cho luồng giao diện tạm thời hiện có.
     * Các thông tin chưa được truyền vào sẽ nhận
     * giá trị mặc định.
     */
    Contact(String name, String phone, String email,
            String note, String addedTime,
            String updatedTime) {

        this(0, name, -1, "", phone, email,
                "", note, addedTime, updatedTime);
    }

    /**
     * Constructor đầy đủ.
     * Dùng khi ánh xạ một bản ghi từ SQLite
     * thành đối tượng Contact trong Java.
     */
    Contact(long id, String name, long classID,
            String className, String phone,
            String email, String workplace,
            String note, String addedTime,
            String updatedTime) {

        // Gán dữ liệu đầu vào cho các thuộc tính
        this.id = id;
        this.name = name;
        this.classID = classID;
        this.className = className;
        this.phone = phone;
        this.email = email;
        this.workplace = workplace;
        this.note = note;
        this.addedTime = addedTime;
        this.updatedTime = updatedTime;
    }

    // ============================
    // CÁC PHƯƠNG THỨC GETTER
    // Dùng để truy xuất thông tin
    // ============================

    long getID() {
        return id;
    }

    String getName() {
        return name;
    }

    long getClassID() {
        return classID;
    }

    String getClassName() {
        return className;
    }

    String getPhone() {
        return phone;
    }

    String getEmail() {
        return email;
    }

    String getWorkplace() {
        return workplace;
    }

    String getNote() {
        return note;
    }

    String getAddedTime() {
        return addedTime;
    }

    String getUpdatedTime() {
        return updatedTime;
    }

    // ============================
    // CÁC PHƯƠNG THỨC SETTER
    // Dùng để cập nhật thông tin
    // ============================

    // Cập nhật mã định danh sinh viên
    void setId(long id) {
        this.id = id;
    }

    // Cập nhật mã lớp liên kết
    void setClassID(long classID) {
        this.classID = classID;
    }
}


