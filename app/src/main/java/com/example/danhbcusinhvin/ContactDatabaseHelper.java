
package com.example.danhbcusinhvin;

// Thư viện cung cấp thông tin môi trường ứng dụng.
import android.content.Context;

// Thư viện đọc kết quả truy vấn SQLite.
import android.database.Cursor;

// Thư viện quản lý cơ sở dữ liệu SQLite.
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Lớp ContactDatabaseHelper: quản lý cơ sở dữ liệu SQLite.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/ContactDatabaseHelper.java
 *
 * Chức năng:
 * - Khởi tạo file cơ sở dữ liệu.
 * - Tạo các bảng lưu trữ thông tin cựu sinh viên.
 * - Thiết lập quan hệ khóa ngoại giữa các bảng.
 * - Kiểm tra và nâng cấp cấu trúc cơ sở dữ liệu.
 * - Giữ lại dữ liệu khi bổ sung các cột mới.
 *
 * Liên kết với:
 * - ContactRepository.java: mở kết nối đọc và ghi SQLite.
 * - Contact.java: mô hình dữ liệu cựu sinh viên.
 *
 * Cơ sở dữ liệu hiện tại gồm hai bảng:
 * - Lop: lưu thông tin lớp, khóa học và khoa.
 * - CuuSinhVien: lưu thông tin liên lạc của cựu sinh viên.
 */

public class ContactDatabaseHelper extends SQLiteOpenHelper {

    // ==========================================
    // CẤU HÌNH CƠ SỞ DỮ LIỆU
    // ==========================================

    // Tên file database trên thiết bị.
    // Giữ nguyên tên cũ để tương thích dữ liệu đã tạo.
    private static final String DATABASE_NAME =
            "ContatDatabaseHelper.db";

    // Phiên bản hiện tại của cơ sở dữ liệu.
    // Khi tăng phiên bản, Android sẽ gọi onUpgrade().
    private static final int DATABASE_VERSION = 2;

    // ==========================================
    // KHAI BÁO TÊN CÁC BẢNG
    // ==========================================

    // Bảng lưu thông tin lớp học.
    public static final String TABLE_CLASSES = "Lop";

    // Bảng lưu thông tin cựu sinh viên.
    public static final String TABLE_CONTACTS = "CuuSinhVien";

    // ==========================================
    // CÁC CỘT TRONG BẢNG LOP
    // ==========================================

    // Khóa chính định danh từng lớp.
    public static final String COLUMN_CLASS_ID = "CLASS_ID";

    // Tên hoặc mã lớp.
    public static final String COLUMN_CLASS_NAME = "TenLop";

    // Năm khóa học.
    public static final String COLUMN_COURSE_YEAR = "Course_Year";

    // Khoa hoặc ngành đào tạo.
    public static final String COLUMN_DEPARTMENT = "Department";

    // ==========================================
    // CÁC CỘT TRONG BẢNG CUUSINHVIEN
    // ==========================================

    // Khóa chính định danh cựu sinh viên.
    public static final String COLUMN_CONTACT_ID = "MSV";

    // Họ và tên cựu sinh viên.
    public static final String COLUMN_NAME = "HoTen";

    // Số điện thoại liên hệ.
    public static final String COLUMN_PHONE = "PHONE";

    // Địa chỉ email.
    public static final String COLUMN_EMAIL = "email";

    // Nơi công tác hiện tại.
    public static final String COLUMN_WORKPLACE = "WORK_PLACE";

    // Ghi chú bổ sung.
    public static final String COLUMN_NOTE = "NOTE";

    // Thời gian tạo bản ghi.
    public static final String COLUMN_CREATED_AT = "ADD_TIME";

    // Thời gian cập nhật bản ghi.
    public static final String COLUMN_UPDATED_AT = "UPDATE_TIME";

    /**
     * Constructor của ContactDatabaseHelper.
     *
     * @param context Môi trường hoạt động của ứng dụng.
     *
     * Truyền tên và phiên bản cơ sở dữ liệu
     * cho lớp SQLiteOpenHelper để quản lý.
     */
    public ContactDatabaseHelper(Context context) {

        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Cấu hình cơ sở dữ liệu trước khi sử dụng.
     */
    @Override
    public void onConfigure(SQLiteDatabase db) {

        super.onConfigure(db);

        // Bật cơ chế kiểm tra ràng buộc khóa ngoại.
        // Đảm bảo CLASS_ID tham chiếu đến lớp hợp lệ
        // hoặc nhận giá trị NULL.
        db.setForeignKeyConstraintsEnabled(true);
    }

    /**
     * Khởi tạo cơ sở dữ liệu lần đầu tiên.
     *
     * Android tự động gọi phương thức này khi
     * database chưa tồn tại và được mở lần đầu.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {

        // Tạo các bảng cần thiết.
        createTables(db);

        // Kiểm tra và bổ sung các cột dữ liệu.
        ensureCompatibleColumns(db);

        // Khởi tạo 50 cựu sinh viên và 10 lớp mẫu.
        // Chỉ thực hiện khi database được tạo lần đầu.
        SampleData.seed(db);
    }

    /**
     * Nâng cấp cấu trúc cơ sở dữ liệu.
     *
     * @param db Cơ sở dữ liệu cần nâng cấp.
     * @param oldVersion Phiên bản cũ.
     * @param newVersion Phiên bản mới.
     *
     * Phương thức được gọi khi DATABASE_VERSION tăng.
     */
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Bổ sung các cột còn thiếu.
        // Không xóa toàn bộ bảng và dữ liệu cũ.
        ensureCompatibleColumns(db);
    }

    // ==========================================
    // KHỞI TẠO CẤU TRÚC CÁC BẢNG
    // ==========================================

    /**
     * Tạo bảng Lop và CuuSinhVien.
     *
     * Quan hệ giữa hai bảng là một - nhiều:
     * Một lớp có thể có nhiều cựu sinh viên.
     * Mỗi cựu sinh viên thuộc tối đa một lớp.
     */
    private void createTables(SQLiteDatabase db) {

        // Tạo bảng Lop nếu chưa tồn tại.
        //
        // INTEGER PRIMARY KEY:
        // Khai báo khóa chính kiểu số nguyên.
        //
        // AUTOINCREMENT:
        // Tự động sinh mã định danh mới.
        //
        // NOT NULL:
        // Không cho phép dữ liệu nhận giá trị NULL.
        //
        // DEFAULT:
        // Cung cấp giá trị mặc định cho cột.

        db.execSQL("CREATE TABLE IF NOT EXISTS "
                + TABLE_CLASSES + " ("

                + COLUMN_CLASS_ID
                + " INTEGER PRIMARY KEY AUTOINCREMENT, "

                + COLUMN_CLASS_NAME
                + " TEXT NOT NULL, "

                + COLUMN_COURSE_YEAR
                + " INTEGER NOT NULL DEFAULT 0, "

                + COLUMN_DEPARTMENT
                + " TEXT NOT NULL DEFAULT ''"

                + ")");

        // Tạo bảng CuuSinhVien nếu chưa tồn tại.
        //
        // MSV là khóa chính của cựu sinh viên.
        // CLASS_ID là khóa ngoại tham chiếu bảng Lop.
        //
        // ON UPDATE CASCADE:
        // Khi mã lớp thay đổi, khóa ngoại được cập nhật.
        //
        // ON DELETE SET NULL:
        // Khi lớp bị xóa, thông tin sinh viên vẫn được
        // giữ lại nhưng CLASS_ID được đặt thành NULL.

        db.execSQL("CREATE TABLE IF NOT EXISTS "
                + TABLE_CONTACTS + " ("

                + COLUMN_CONTACT_ID
                + " INTEGER PRIMARY KEY AUTOINCREMENT, "

                + COLUMN_NAME + " TEXT NOT NULL, "

                + COLUMN_CLASS_ID + " INTEGER, "

                + COLUMN_PHONE + " TEXT, "

                + COLUMN_EMAIL + " TEXT, "

                + COLUMN_WORKPLACE + " TEXT, "

                + COLUMN_NOTE + " TEXT, "

                + COLUMN_CREATED_AT + " TEXT, "

                + COLUMN_UPDATED_AT + " TEXT, "

                + "FOREIGN KEY (" + COLUMN_CLASS_ID
                + ") REFERENCES "

                + TABLE_CLASSES + "("
                + COLUMN_CLASS_ID + ")"

                + " ON UPDATE CASCADE ON DELETE SET NULL"

                + ")");
    }

    // ==========================================
    // KIỂM TRA TÍNH TƯƠNG THÍCH CƠ SỞ DỮ LIỆU
    // ==========================================

    /**
     * Kiểm tra và bổ sung các cột còn thiếu.
     *
     * Giúp database phiên bản cũ tương thích
     * với cấu trúc dữ liệu mới của ứng dụng.
     */
    private void ensureCompatibleColumns(SQLiteDatabase db) {

        // Đảm bảo các bảng cần thiết đã tồn tại.
        createTables(db);

        // Kiểm tra các cột trong bảng Lop.
        ensureColumn(
                db, TABLE_CLASSES,
                COLUMN_CLASS_NAME,
                "TEXT NOT NULL DEFAULT ''"
        );

        ensureColumn(
                db, TABLE_CLASSES,
                COLUMN_COURSE_YEAR,
                "INTEGER NOT NULL DEFAULT 0"
        );

        ensureColumn(
                db, TABLE_CLASSES,
                COLUMN_DEPARTMENT,
                "TEXT NOT NULL DEFAULT ''"
        );

        // Kiểm tra tên cột cũ bị viết sai chính tả.
        // Chuyển dữ liệu từ Deparment sang Department.
        if (hasColumn(db, TABLE_CLASSES, "Deparment")) {

            db.execSQL("UPDATE " + TABLE_CLASSES

                    + " SET " + COLUMN_DEPARTMENT

                    + " = Deparment WHERE "

                    + COLUMN_DEPARTMENT + " = ''");
        }

        // Kiểm tra các cột trong bảng CuuSinhVien.

        // Cột họ và tên.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_NAME, "TEXT"
        );

        // Cột khóa ngoại liên kết với bảng Lop.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_CLASS_ID,

                "INTEGER REFERENCES "
                        + TABLE_CLASSES + "("
                        + COLUMN_CLASS_ID + ")"
                        + " ON DELETE SET NULL"
        );

        // Cột số điện thoại.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_PHONE, "TEXT"
        );

        // Cột địa chỉ email.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_EMAIL, "TEXT"
        );

        // Cột nơi công tác.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_WORKPLACE, "TEXT"
        );

        // Cột ghi chú.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_NOTE, "TEXT"
        );

        // Cột thời gian tạo.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_CREATED_AT, "TEXT"
        );

        // Cột thời gian cập nhật.
        ensureColumn(
                db, TABLE_CONTACTS,
                COLUMN_UPDATED_AT, "TEXT"
        );
    }

    /**
     * Bổ sung một cột nếu cột đó chưa tồn tại.
     *
     * @param db Cơ sở dữ liệu.
     * @param table Tên bảng cần kiểm tra.
     * @param column Tên cột cần bổ sung.
     * @param definition Kiểu dữ liệu và ràng buộc.
     */
    private void ensureColumn(
            SQLiteDatabase db,
            String table,
            String column,
            String definition) {

        // Kiểm tra sự tồn tại của cột trước khi thêm.
        if (!hasColumn(db, table, column)) {

            // ALTER TABLE ADD COLUMN bổ sung cột mới
            // mà không cần xóa toàn bộ bảng.
            db.execSQL(
                    "ALTER TABLE " + table
                            + " ADD COLUMN " + column
                            + " " + definition
            );
        }
    }

    /**
     * Kiểm tra một cột có tồn tại trong bảng hay không.
     *
     * @return true nếu tìm thấy cột,
     *         false nếu không tìm thấy.
     */
    private boolean hasColumn(
            SQLiteDatabase db,
            String table,
            String column) {

        // PRAGMA table_info trả về thông tin cấu trúc bảng.
        // Cursor dùng để duyệt kết quả truy vấn.
        //
        // try-with-resources giúp tự động đóng Cursor
        // sau khi xử lý xong, tránh rò rỉ tài nguyên.

        try (Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + table + ")",
                null)) {

            // Xác định vị trí cột chứa tên trường dữ liệu.
            int nameColumn = cursor.getColumnIndex("name");

            // Duyệt qua toàn bộ các cột trong bảng.
            while (cursor.moveToNext()) {

                // So sánh tên cột, không phân biệt hoa thường.
                if (column.equalsIgnoreCase(
                        cursor.getString(nameColumn))) {

                    return true;
                }
            }
        }

        // Không tìm thấy cột cần kiểm tra.
        return false;
    }
}
