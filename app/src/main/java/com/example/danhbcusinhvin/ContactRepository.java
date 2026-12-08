
package com.example.danhbcusinhvin;

import android.content.ContentValues;
import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/**
 * ContactRepository: tầng truy xuất dữ liệu SQLite.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/ContactRepository.java
 *
 * Liên kết với:
 * - ContactDatabaseHelper.java: quản lý database.
 * - Contact.java: mô hình dữ liệu.
 * - MainActivity.java: điều khiển màn hình chính.
 * - SampleData.java: cung cấp dữ liệu mẫu ban đầu.
 */

public class ContactRepository {

    private final ContactDatabaseHelper helper;
    private SQLiteDatabase db;

    public ContactRepository(Context context) {
        helper = new ContactDatabaseHelper(context);
    }

    // Mở database để ghi dữ liệu.
    public void opentoWrite() {
        db = helper.getWritableDatabase();
    }

    // Mở database để đọc dữ liệu.
    public void opentoRead() {
        db = helper.getReadableDatabase();
    }

    // Đóng kết nối và giải phóng tài nguyên.
    public void close() {
        helper.close();
        db = null;
    }

    /**
     * Đọc toàn bộ danh sách cựu sinh viên.
     *
     * LEFT JOIN kết hợp bảng CuuSinhVien với bảng Lop.
     * Giúp lấy được tên lớp thay vì chỉ lấy khóa ngoại.
     */
    public List<Contact> getAllContacts() {

        List<Contact> contacts = new ArrayList<>();

        SQLiteDatabase database =
                helper.getReadableDatabase();

        String sql =
                "SELECT c.*, l.TenLop AS DisplayClassName "
                        + "FROM CuuSinhVien c "
                        + "LEFT JOIN Lop l "
                        + "ON c.CLASS_ID = l.CLASS_ID "
                        + "ORDER BY c.HoTen COLLATE NOCASE";

        try (Cursor cursor = database.rawQuery(sql, null)) {

            while (cursor.moveToNext()) {

                int classColumn =
                        cursor.getColumnIndexOrThrow("CLASS_ID");

                long classId = cursor.isNull(classColumn)
                        ? -1
                        : cursor.getLong(classColumn);

                Contact contact = new Contact(
                        cursor.getLong(
                                cursor.getColumnIndexOrThrow("MSV")
                        ),
                        readText(cursor, "HoTen"),
                        classId,
                        readText(cursor, "DisplayClassName"),
                        readText(cursor, "PHONE"),
                        readText(cursor, "email"),
                        readText(cursor, "WORK_PLACE"),
                        readText(cursor, "NOTE"),
                        readText(cursor, "ADD_TIME"),
                        readText(cursor, "UPDATE_TIME")
                );

                contacts.add(contact);
            }
        }

        return contacts;
    }

    // Chuyển giá trị NULL trong SQLite thành chuỗi rỗng.
    private String readText(Cursor cursor, String column) {

        int index = cursor.getColumnIndexOrThrow(column);

        return cursor.isNull(index)
                ? ""
                : cursor.getString(index);
    }

    /**
     * Tìm khóa chính của lớp dựa trên tên lớp.
     * Nếu chưa tồn tại thì tạo lớp mới.
     */
    private long findOrCreateClass(
            SQLiteDatabase database, String className) {

        if (className == null || className.trim().isEmpty()) {
            return -1;
        }

        className = className.trim();

        try (Cursor cursor = database.rawQuery(
                "SELECT CLASS_ID FROM Lop "
                        + "WHERE TenLop = ? COLLATE NOCASE "
                        + "ORDER BY CLASS_ID LIMIT 1",
                new String[]{className})) {

            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }

        // Tạo lớp mới nếu không tìm thấy.
        // Năm khóa và khoa sử dụng giá trị mặc định của CSDL.
        ContentValues values = new ContentValues();
        values.put("TenLop", className);

        return database.insertOrThrow(
                ContactDatabaseHelper.TABLE_CLASSES,
                null,
                values
        );
    }

    /**
     * Chuyển đối tượng Contact thành dữ liệu SQLite.
     */
    private ContentValues toValues(
            SQLiteDatabase database, Contact contact) {

        ContentValues values = new ContentValues();

        values.put("HoTen", contact.name);
        values.put("PHONE", contact.phone);
        values.put("email", contact.email);
        values.put("WORK_PLACE", contact.workplace);
        values.put("NOTE", contact.note);
        values.put("ADD_TIME", contact.addedTime);
        values.put("UPDATE_TIME", contact.updatedTime);

        long classId = findOrCreateClass(
                database, contact.className
        );

        // Nếu chưa nhập lớp thì lưu khóa ngoại NULL.
        if (classId > 0) {
            values.put("CLASS_ID", classId);
        } else {
            values.putNull("CLASS_ID");
        }

        return values;
    }

    /**
     * Thêm cựu sinh viên mới vào SQLite.
     */
    public long insertContact(Contact contact) {

        SQLiteDatabase database =
                helper.getWritableDatabase();

        database.beginTransaction();

        try {

            long id = database.insertOrThrow(
                    ContactDatabaseHelper.TABLE_CONTACTS,
                    null,
                    toValues(database, contact)
            );

            database.setTransactionSuccessful();

            return id;

        } finally {
            database.endTransaction();
        }
    }

    /**
     * Cập nhật thông tin cựu sinh viên theo khóa chính MSV.
     */
    public int updateContact(Contact contact) {

        SQLiteDatabase database =
                helper.getWritableDatabase();

        database.beginTransaction();

        try {

            int rows = database.update(
                    ContactDatabaseHelper.TABLE_CONTACTS,
                    toValues(database, contact),
                    "MSV = ?",
                    new String[]{String.valueOf(contact.id)}
            );

            if (rows == 1) {
                database.setTransactionSuccessful();
            }

            return rows;

        } finally {
            database.endTransaction();
        }
    }

    /**
     * Xóa một cựu sinh viên theo khóa chính.
     */
    public int deleteContact(long id) {

        SQLiteDatabase database =
                helper.getWritableDatabase();

        return database.delete(
                ContactDatabaseHelper.TABLE_CONTACTS,
                "MSV = ?",
                new String[]{String.valueOf(id)}
        );
    }

    /**
     * Xóa toàn bộ cựu sinh viên.
     * Không xóa bảng lớp và cấu trúc database.
     */
    public int deleteAllContacts() {

        SQLiteDatabase database =
                helper.getWritableDatabase();

        return database.delete(
                ContactDatabaseHelper.TABLE_CONTACTS,
                null,
                null
        );
    }
}

