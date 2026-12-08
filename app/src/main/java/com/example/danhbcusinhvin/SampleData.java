package com.example.danhbcusinhvin;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

/**
 * Lớp SampleData: khởi tạo dữ liệu mẫu.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/SampleData.java
 *
 * Chức năng:
 * - Tạo 10 lớp thuộc 5 khoa.
 * - Tạo 50 cựu sinh viên giả lập.
 * - Liên kết sinh viên với lớp thông qua khóa ngoại.
 * - Cung cấp dữ liệu phục vụ kiểm thử ứng dụng.
 *
 * Liên kết với:
 * - ContactDatabaseHelper.java.
 * - Bảng Lop trong SQLite.
 * - Bảng CuuSinhVien trong SQLite.
 *
 * Toàn bộ hồ sơ dưới đây là dữ liệu giả lập.
 */

final class SampleData {

    // Danh sách 10 lớp mẫu.
    private static final String[] CLASSES = {
            "KPM64DH", "KPM65DH",
            "KT64DH", "KT65DH",
            "DIEN64DH", "DIEN65DH",
            "CK64DH", "CK65DH",
            "NN64DH", "NN65DH"
    };

    // Danh sách 5 khoa đào tạo.
    private static final String[] DEPARTMENTS = {
            "Công nghệ thông tin",
            "Kinh tế",
            "Điện",
            "Cơ khí",
            "Ngoại ngữ"
    };

    // Danh sách 50 họ tên giả lập.
    private static final String[] NAMES = {
            "Nguyễn Văn An",
            "Trần Minh Anh",
            "Lê Hoàng Nam",
            "Phạm Đức Huy",
            "Nguyễn Thu Hà",
            "Đỗ Minh Quân",
            "Bùi Thanh Tùng",
            "Hoàng Hải Yến",
            "Vũ Anh Tuấn",
            "Phan Ngọc Mai",

            "Nguyễn Quang Huy",
            "Trần Đức Long",
            "Lê Thùy Linh",
            "Phạm Minh Đức",
            "Đặng Thanh Hà",
            "Bùi Quốc Bảo",
            "Hoàng Minh Châu",
            "Vũ Hải Nam",
            "Đỗ Thu Trang",
            "Nguyễn Khánh Linh",

            "Trần Văn Dũng",
            "Lê Minh Khang",
            "Phạm Tuấn Anh",
            "Hoàng Đức Thành",
            "Nguyễn Hải Anh",
            "Bùi Phương Thảo",
            "Vũ Ngọc Hân",
            "Đặng Văn Minh",
            "Đỗ Anh Duy",
            "Trần Hoàng Sơn",

            "Nguyễn Minh Khôi",
            "Lê Đức Anh",
            "Phạm Hải Đăng",
            "Hoàng Tuấn Kiệt",
            "Vũ Thanh Bình",
            "Đặng Quốc Hưng",
            "Bùi Minh Nhật",
            "Trần Anh Khoa",
            "Đỗ Thành Công",
            "Nguyễn Tiến Đạt",

            "Lê Ngọc Anh",
            "Phạm Thu Hương",
            "Hoàng Bảo Ngọc",
            "Nguyễn Mai Phương",
            "Trần Thanh Trúc",
            "Vũ Khánh Vy",
            "Đỗ Phương Anh",
            "Bùi Thảo Nguyên",
            "Đặng Hà My",
            "Lê Minh Thư"
    };

    // Danh sách nơi công tác giả định.
    private static final String[] WORKPLACES = {
            "FPT Software",
            "Viettel",
            "VNPT",
            "MISA",
            "VNG",

            "Vietcombank",
            "BIDV",
            "Techcombank",
            "MB Bank",
            "Công ty tư vấn A",

            "Samsung",
            "LG Electronics",
            "EVN",
            "Canon",
            "Panasonic",

            "Toyota",
            "Honda",
            "VinFast",
            "THACO",
            "Công ty cơ khí B",

            "Trung tâm ngoại ngữ A",
            "Trung tâm ngoại ngữ B",
            "Công ty dịch thuật A",
            "Công ty giáo dục B",
            "Công ty thương mại C"
    };

    // Ngăn việc khởi tạo đối tượng SampleData.
    private SampleData() {
    }

    /**
     * Khởi tạo dữ liệu mẫu trong database mới.
     *
     * @param db Cơ sở dữ liệu SQLite đã được tạo bảng.
     */
    static void seed(SQLiteDatabase db) {

        // Mảng lưu khóa chính của 10 lớp.
        long[] classIds = new long[CLASSES.length];

        // =====================================
        // PHẦN 1: THÊM DỮ LIỆU BẢNG LOP
        // =====================================

        for (int i = 0; i < CLASSES.length; i++) {

            // ContentValues lưu dữ liệu theo cặp cột - giá trị.
            ContentValues values = new ContentValues();

            // Thêm tên lớp.
            values.put(
                    ContactDatabaseHelper.COLUMN_CLASS_NAME,
                    CLASSES[i]
            );

            // Thêm năm khóa học giả định.
            values.put(
                    ContactDatabaseHelper.COLUMN_COURSE_YEAR,
                    2020 + i % 2
            );

            // Mỗi khoa có hai lớp.
            values.put(
                    ContactDatabaseHelper.COLUMN_DEPARTMENT,
                    DEPARTMENTS[i / 2]
            );

            // Thêm lớp vào SQLite và lưu khóa chính.
            classIds[i] = db.insertOrThrow(
                    ContactDatabaseHelper.TABLE_CLASSES,
                    null,
                    values
            );
        }

        // =====================================
        // PHẦN 2: THÊM 50 CỰU SINH VIÊN
        // =====================================

        for (int i = 0; i < NAMES.length; i++) {

            ContentValues values = new ContentValues();

            // Mỗi lớp có 5 cựu sinh viên.
            int classIndex = i / 5;

            // Thêm họ và tên.
            values.put(
                    ContactDatabaseHelper.COLUMN_NAME,
                    NAMES[i]
            );

            // Thiết lập khóa ngoại liên kết với bảng Lop.
            values.put(
                    ContactDatabaseHelper.COLUMN_CLASS_ID,
                    classIds[classIndex]
            );

            // Để trống số điện thoại nhằm tránh sử dụng
            // nhầm số điện thoại của người thật.
            values.put(
                    ContactDatabaseHelper.COLUMN_PHONE,
                    ""
            );

            // Tạo địa chỉ email giả lập.
            values.put(
                    ContactDatabaseHelper.COLUMN_EMAIL,
                    "alumni" + (i + 1) + "@example.com"
            );

            // Thêm nơi công tác.
            values.put(
                    ContactDatabaseHelper.COLUMN_WORKPLACE,
                    WORKPLACES[i / 2]
            );

            // Đánh dấu đây là dữ liệu kiểm thử.
            values.put(
                    ContactDatabaseHelper.COLUMN_NOTE,
                    "Dữ liệu mẫu phục vụ kiểm thử"
            );

            // Thời gian tạo bản ghi mẫu.
            values.put(
                    ContactDatabaseHelper.COLUMN_CREATED_AT,
                    "2026-12-07 08:00"
            );

            // Thời gian cập nhật bản ghi mẫu.
            values.put(
                    ContactDatabaseHelper.COLUMN_UPDATED_AT,
                    "2026-12-07 08:00"
            );

            // Lưu bản ghi cựu sinh viên vào SQLite.
            db.insertOrThrow(
                    ContactDatabaseHelper.TABLE_CONTACTS,
                    null,
                    values
            );
        }
    }
}

