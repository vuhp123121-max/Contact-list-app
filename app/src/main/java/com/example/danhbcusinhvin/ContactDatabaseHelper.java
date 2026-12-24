package com.example.danhbcusinhvin;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Tạo và nâng cấp cấu trúc SQLite của ứng dụng. */
public class ContactDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ContatDatabaseHelper.db";
    private static final int DATABASE_VERSION = 4;

    public static final String TABLE_CLASSES = "NhomKhoa";
    public static final String TABLE_CONTACTS = "CuuSinhVien";
    public static final String TABLE_JOBS = "CongViec";

    public static final String COLUMN_CLASS_ID = "MaLop";
    public static final String COLUMN_CLASS_CODE = "CLASS_CODE"; // Cột cũ, chỉ dùng khi chuyển dữ liệu.
    public static final String COLUMN_CLASS_NAME = "TenLop";
    public static final String COLUMN_COURSE_YEAR = "KhoaHoc";

    public static final String COLUMN_CONTACT_ID = "MSV";
    public static final String COLUMN_NAME = "HoTen";
    public static final String COLUMN_PHONE = "PHONE";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_WORKPLACE = "WORK_PLACE";
    public static final String COLUMN_NOTE = "NOTE";
    public static final String COLUMN_CREATED_AT = "ADD_TIME";
    public static final String COLUMN_UPDATED_AT = "UPDATE_TIME";

    public static final String COLUMN_JOB_ID = "MaCongViec";
    public static final String COLUMN_JOB_NAME = "TenCongViec";
    public static final String COLUMN_JOB_WORKPLACE = "NoiLamViec";
    public static final String COLUMN_JOB_CONTACT_ID = "MSV";
    public static final String COLUMN_JOB_CREATED_AT = "CreatedAt";
    public static final String COLUMN_JOB_UPDATED_AT = "UpdatedAt";

    private static final String LEGACY_TABLE_CLASSES = "Lop";
    private static final String LEGACY_CLASS_ID = "CLASS_ID";
    private static final String LEGACY_CLASS_NAME = "TenLop";
    private static final String LEGACY_COURSE_YEAR = "Course_Year";

    public ContactDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createNewTables(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            migrateLegacyDatabase(db);
        }
    }

    private void createNewTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CLASSES + " ("
                + COLUMN_CLASS_ID + " TEXT PRIMARY KEY, "
                + COLUMN_CLASS_NAME + " TEXT NOT NULL DEFAULT '', "
                + COLUMN_COURSE_YEAR + " TEXT NOT NULL DEFAULT ''"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CONTACTS + " ("
                + COLUMN_CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_CLASS_ID + " TEXT, "
                + COLUMN_PHONE + " TEXT, "
                + COLUMN_EMAIL + " TEXT, "
                + COLUMN_WORKPLACE + " TEXT, "
                + COLUMN_NOTE + " TEXT, "
                + COLUMN_CREATED_AT + " TEXT, "
                + COLUMN_UPDATED_AT + " TEXT, "
                + "FOREIGN KEY (" + COLUMN_CLASS_ID + ") REFERENCES "
                + TABLE_CLASSES + "(" + COLUMN_CLASS_ID + ") ON UPDATE CASCADE ON DELETE SET NULL"
                + ")");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_JOBS + " ("
                + COLUMN_JOB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_JOB_CONTACT_ID + " INTEGER NOT NULL, "
                + COLUMN_JOB_NAME + " TEXT NOT NULL DEFAULT '', "
                + COLUMN_JOB_WORKPLACE + " TEXT NOT NULL DEFAULT '', "
                + COLUMN_JOB_CREATED_AT + " TEXT, "
                + COLUMN_JOB_UPDATED_AT + " TEXT, "
                + "FOREIGN KEY (" + COLUMN_JOB_CONTACT_ID + ") REFERENCES "
                + TABLE_CONTACTS + "(" + COLUMN_CONTACT_ID + ") ON UPDATE CASCADE ON DELETE CASCADE"
                + ")");
    }

    /** Chuyển các bảng Lop/CuuSinhVien cũ sang cấu trúc có MaLop dạng TEXT. */
    private void migrateLegacyDatabase(SQLiteDatabase db) {
        createLegacyTablesIfMissing(db);
        ensureLegacyColumn(db, LEGACY_TABLE_CLASSES, LEGACY_CLASS_NAME, "TEXT NOT NULL DEFAULT ''");
        ensureLegacyColumn(db, LEGACY_TABLE_CLASSES, LEGACY_COURSE_YEAR, "INTEGER NOT NULL DEFAULT 0");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_NAME, "TEXT NOT NULL DEFAULT ''");
        ensureLegacyColumn(db, TABLE_CONTACTS, LEGACY_CLASS_ID, "INTEGER");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_CLASS_CODE, "TEXT");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_PHONE, "TEXT");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_EMAIL, "TEXT");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_WORKPLACE, "TEXT");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_NOTE, "TEXT");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_CREATED_AT, "TEXT");
        ensureLegacyColumn(db, TABLE_CONTACTS, COLUMN_UPDATED_AT, "TEXT");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CLASSES + " ("
                + COLUMN_CLASS_ID + " TEXT PRIMARY KEY, "
                + COLUMN_CLASS_NAME + " TEXT NOT NULL DEFAULT '', "
                + COLUMN_COURSE_YEAR + " TEXT NOT NULL DEFAULT ''"
                + ")");

        // Mã lớp số cũ được chuyển thành chuỗi để giữ nguyên liên kết.
        db.execSQL("INSERT OR IGNORE INTO " + TABLE_CLASSES + " ("
                + COLUMN_CLASS_ID + ", " + COLUMN_CLASS_NAME + ", " + COLUMN_COURSE_YEAR + ") "
                + "SELECT CAST(" + LEGACY_CLASS_ID + " AS TEXT), COALESCE(" + LEGACY_CLASS_NAME
                + ", ''), CAST(" + LEGACY_COURSE_YEAR + " AS TEXT) FROM " + LEGACY_TABLE_CLASSES
                + " WHERE " + LEGACY_CLASS_ID + " IS NOT NULL");

        // Mã chữ-số cũ được giữ nguyên; nếu chưa có tên lớp thì tạm dùng chính mã lớp.
        db.execSQL("INSERT OR IGNORE INTO " + TABLE_CLASSES + " ("
                + COLUMN_CLASS_ID + ", " + COLUMN_CLASS_NAME + ", " + COLUMN_COURSE_YEAR + ") "
                + "SELECT DISTINCT " + COLUMN_CLASS_CODE + ", " + COLUMN_CLASS_CODE + ", '' FROM "
                + TABLE_CONTACTS + " WHERE " + COLUMN_CLASS_CODE + " IS NOT NULL AND TRIM("
                + COLUMN_CLASS_CODE + ") <> ''");

        // Tạo một hàng lớp cho mọi mã số cũ chưa được bảng Lop ghi nhận.
        db.execSQL("INSERT OR IGNORE INTO " + TABLE_CLASSES + " ("
                + COLUMN_CLASS_ID + ", " + COLUMN_CLASS_NAME + ", " + COLUMN_COURSE_YEAR + ") "
                + "SELECT DISTINCT CAST(c." + LEGACY_CLASS_ID + " AS TEXT), "
                + "CAST(c." + LEGACY_CLASS_ID + " AS TEXT), '' FROM " + TABLE_CONTACTS + " c "
                + "LEFT JOIN " + LEGACY_TABLE_CLASSES + " l ON c." + LEGACY_CLASS_ID + " = l."
                + LEGACY_CLASS_ID + " WHERE c." + LEGACY_CLASS_ID + " IS NOT NULL AND l."
                + LEGACY_CLASS_ID + " IS NULL");

        db.execSQL("DROP TABLE IF EXISTS CuuSinhVien_New");
        db.execSQL("CREATE TABLE CuuSinhVien_New ("
                + COLUMN_CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_CLASS_ID + " TEXT, "
                + COLUMN_PHONE + " TEXT, "
                + COLUMN_EMAIL + " TEXT, "
                + COLUMN_WORKPLACE + " TEXT, "
                + COLUMN_NOTE + " TEXT, "
                + COLUMN_CREATED_AT + " TEXT, "
                + COLUMN_UPDATED_AT + " TEXT, "
                + "FOREIGN KEY (" + COLUMN_CLASS_ID + ") REFERENCES "
                + TABLE_CLASSES + "(" + COLUMN_CLASS_ID + ") ON UPDATE CASCADE ON DELETE SET NULL"
                + ")");

        // Chuyển nguyên thông tin cựu sinh viên và ưu tiên mã chữ-số nếu bản ghi đã có.
        db.execSQL("INSERT INTO CuuSinhVien_New (" + COLUMN_CONTACT_ID + ", " + COLUMN_NAME + ", "
                + COLUMN_CLASS_ID + ", " + COLUMN_PHONE + ", " + COLUMN_EMAIL + ", "
                + COLUMN_WORKPLACE + ", " + COLUMN_NOTE + ", " + COLUMN_CREATED_AT + ", "
                + COLUMN_UPDATED_AT + ") SELECT " + COLUMN_CONTACT_ID + ", " + COLUMN_NAME + ", "
                + "COALESCE(NULLIF(" + COLUMN_CLASS_CODE + ", ''), CAST(" + LEGACY_CLASS_ID
                + " AS TEXT)), " + COLUMN_PHONE + ", " + COLUMN_EMAIL + ", " + COLUMN_WORKPLACE
                + ", " + COLUMN_NOTE + ", " + COLUMN_CREATED_AT + ", " + COLUMN_UPDATED_AT
                + " FROM " + TABLE_CONTACTS);

        db.execSQL("DROP TABLE " + TABLE_CONTACTS);
        db.execSQL("DROP TABLE " + LEGACY_TABLE_CLASSES);
        db.execSQL("ALTER TABLE CuuSinhVien_New RENAME TO " + TABLE_CONTACTS);

        createJobsTable(db);
        // Chuyển nơi làm việc cũ thành một mục công việc hiện tại nếu có dữ liệu.
        db.execSQL("INSERT INTO " + TABLE_JOBS + " (" + COLUMN_JOB_CONTACT_ID + ", "
                + COLUMN_JOB_NAME + ", " + COLUMN_JOB_WORKPLACE + ", " + COLUMN_JOB_CREATED_AT
                + ", " + COLUMN_JOB_UPDATED_AT + ") SELECT " + COLUMN_CONTACT_ID
                + ", 'Công việc hiện tại', " + COLUMN_WORKPLACE + ", " + COLUMN_CREATED_AT
                + ", " + COLUMN_UPDATED_AT + " FROM " + TABLE_CONTACTS
                + " WHERE " + COLUMN_WORKPLACE + " IS NOT NULL AND TRIM(" + COLUMN_WORKPLACE + ") <> ''");
    }

    private void createJobsTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_JOBS + " ("
                + COLUMN_JOB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_JOB_CONTACT_ID + " INTEGER NOT NULL, "
                + COLUMN_JOB_NAME + " TEXT NOT NULL DEFAULT '', "
                + COLUMN_JOB_WORKPLACE + " TEXT NOT NULL DEFAULT '', "
                + COLUMN_JOB_CREATED_AT + " TEXT, "
                + COLUMN_JOB_UPDATED_AT + " TEXT, "
                + "FOREIGN KEY (" + COLUMN_JOB_CONTACT_ID + ") REFERENCES "
                + TABLE_CONTACTS + "(" + COLUMN_CONTACT_ID + ") ON UPDATE CASCADE ON DELETE CASCADE"
                + ")");
    }

    private void createLegacyTablesIfMissing(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + LEGACY_TABLE_CLASSES + " ("
                + LEGACY_CLASS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + LEGACY_CLASS_NAME + " TEXT NOT NULL DEFAULT '', "
                + LEGACY_COURSE_YEAR + " INTEGER NOT NULL DEFAULT 0, Department TEXT NOT NULL DEFAULT ''"
                + ")");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CONTACTS + " ("
                + COLUMN_CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL DEFAULT '', " + LEGACY_CLASS_ID + " INTEGER, "
                + COLUMN_CLASS_CODE + " TEXT, " + COLUMN_PHONE + " TEXT, " + COLUMN_EMAIL + " TEXT, "
                + COLUMN_WORKPLACE + " TEXT, " + COLUMN_NOTE + " TEXT, " + COLUMN_CREATED_AT + " TEXT, "
                + COLUMN_UPDATED_AT + " TEXT, FOREIGN KEY (" + LEGACY_CLASS_ID + ") REFERENCES "
                + LEGACY_TABLE_CLASSES + "(" + LEGACY_CLASS_ID + ") ON DELETE SET NULL"
                + ")");
    }

    private void ensureLegacyColumn(SQLiteDatabase db, String table, String column, String definition) {
        if (!hasColumn(db, table, column)) {
            db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private boolean hasColumn(SQLiteDatabase db, String table, String column) {
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int nameColumn = cursor.getColumnIndexOrThrow("name");
            while (cursor.moveToNext()) {
                if (column.equalsIgnoreCase(cursor.getString(nameColumn))) return true;
            }
        }
        return false;
    }
}
