package com.example.danhbcusinhvin;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Cung cấp các thao tác đọc và ghi liên hệ trong SQLite. */
public class ContactRepository {
    private final ContactDatabaseHelper helper;

    public ContactRepository(Context context) {
        helper = new ContactDatabaseHelper(context.getApplicationContext());
    }

    /** Lấy toàn bộ liên hệ, kèm tên lớp nếu liên hệ có mã lớp hợp lệ. */
    public List<Contact> getAllContacts() {
        List<Contact> contacts = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        /** Tập lệnh mong muốn SELECT contact_id, contact_name, class_id, class_name, phone, email, workplace
         *  note, created_at, update_at FROM Contact LEFT JOIN Classes ON Contact.class_id = Classes.class_id */
        String sql = "SELECT c." + ContactDatabaseHelper.COLUMN_CONTACT_ID + " AS contact_id, "
                + "c." + ContactDatabaseHelper.COLUMN_NAME + " AS contact_name, "
                + "COALESCE(c." + ContactDatabaseHelper.COLUMN_CLASS_CODE + ", CAST(c."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " AS TEXT)) AS class_id, "
                + "l." + ContactDatabaseHelper.COLUMN_CLASS_NAME + " AS class_name, "
                + "c." + ContactDatabaseHelper.COLUMN_PHONE + " AS phone, "
                + "c." + ContactDatabaseHelper.COLUMN_EMAIL + " AS email, "
                + "c." + ContactDatabaseHelper.COLUMN_WORKPLACE + " AS workplace, "
                + "c." + ContactDatabaseHelper.COLUMN_NOTE + " AS note, "
                + "c." + ContactDatabaseHelper.COLUMN_CREATED_AT + " AS created_at, "
                + "c." + ContactDatabaseHelper.COLUMN_UPDATED_AT + " AS updated_at "
                + "FROM " + ContactDatabaseHelper.TABLE_CONTACTS + " c "
                + "LEFT JOIN " + ContactDatabaseHelper.TABLE_CLASSES + " l ON c."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " = l."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " ORDER BY c."
                + ContactDatabaseHelper.COLUMN_NAME + " COLLATE NOCASE";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            while (cursor.moveToNext()) {
                int classIdColumn = cursor.getColumnIndexOrThrow("class_id");
                String classId = cursor.getString(classIdColumn);
                contacts.add(new Contact(
                        cursor.getLong(cursor.getColumnIndexOrThrow("contact_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("contact_name")),
                        classId,
                        cursor.getString(cursor.getColumnIndexOrThrow("class_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                        cursor.getString(cursor.getColumnIndexOrThrow("email")),
                        cursor.getString(cursor.getColumnIndexOrThrow("workplace")),
                        cursor.getString(cursor.getColumnIndexOrThrow("note")),
                        cursor.getString(cursor.getColumnIndexOrThrow("created_at")),
                        cursor.getString(cursor.getColumnIndexOrThrow("updated_at"))
                ));
            }
        }
        return contacts;
    }
    /** Các Action phải làm :
     *  +Lấy Liên hệ theo mã Sinh Viên
     *  +Thêm Liên hệ và trả ve MSV
     *  + Cập nhật MSV trả về số dùng được cập nhật
     *  + Xóa 1 liên hệ trả về số dùng cần xóa
     *  + Xóa toàn bộ liên hệ */
    /** Lấy một liên hệ theo mã MSV; trả về null nếu không tìm thấy. */
    public Contact getContact(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        String sql = "SELECT c." + ContactDatabaseHelper.COLUMN_CONTACT_ID + " AS contact_id, "
                + "c." + ContactDatabaseHelper.COLUMN_NAME + " AS contact_name, "
                + "COALESCE(c." + ContactDatabaseHelper.COLUMN_CLASS_CODE + ", CAST(c."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " AS TEXT)) AS class_id, "
                + "l." + ContactDatabaseHelper.COLUMN_CLASS_NAME + " AS class_name, "
                + "c." + ContactDatabaseHelper.COLUMN_PHONE + " AS phone, "
                + "c." + ContactDatabaseHelper.COLUMN_EMAIL + " AS email, "
                + "c." + ContactDatabaseHelper.COLUMN_WORKPLACE + " AS workplace, "
                + "c." + ContactDatabaseHelper.COLUMN_NOTE + " AS note, "
                + "c." + ContactDatabaseHelper.COLUMN_CREATED_AT + " AS created_at, "
                + "c." + ContactDatabaseHelper.COLUMN_UPDATED_AT + " AS updated_at "
                + "FROM " + ContactDatabaseHelper.TABLE_CONTACTS + " c LEFT JOIN "
                + ContactDatabaseHelper.TABLE_CLASSES + " l ON c."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " = l."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " WHERE c."
                + ContactDatabaseHelper.COLUMN_CONTACT_ID + " = ?";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (!cursor.moveToFirst()) return null;
            int classIdColumn = cursor.getColumnIndexOrThrow("class_id");
            return new Contact(
                    cursor.getLong(cursor.getColumnIndexOrThrow("contact_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("contact_name")),
                    cursor.getString(classIdColumn),
                    cursor.getString(cursor.getColumnIndexOrThrow("class_name")),
                    cursor.getString(cursor.getColumnIndexOrThrow("phone")),
                    cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("workplace")),
                    cursor.getString(cursor.getColumnIndexOrThrow("note")),
                    cursor.getString(cursor.getColumnIndexOrThrow("created_at")),
                    cursor.getString(cursor.getColumnIndexOrThrow("updated_at"))
            );
        }
    }

    /** Thêm liên hệ và trả về MSV mới; trả -1 nếu thao tác thất bại. */
    public long insert(Contact contact) {
        if (contact == null) throw new IllegalArgumentException("contact không được null");
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert(ContactDatabaseHelper.TABLE_CONTACTS, null, toContentValues(contact, true));
    }

    /** Cập nhật theo MSV; trả về số dòng được cập nhật. */
    public int update(Contact contact) {
        if (contact == null) throw new IllegalArgumentException("contact không được null");
        if (contact.id <= 0) return 0;
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(ContactDatabaseHelper.TABLE_CONTACTS, toContentValues(contact, false),
                ContactDatabaseHelper.COLUMN_CONTACT_ID + " = ?",
                new String[]{String.valueOf(contact.id)});
    }

    /** Xóa một liên hệ theo MSV; trả về số dòng được xóa. */
    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(ContactDatabaseHelper.TABLE_CONTACTS,
                ContactDatabaseHelper.COLUMN_CONTACT_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /** Xóa toàn bộ liên hệ; trả về số dòng được xóa. */
    public int deleteAll() {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(ContactDatabaseHelper.TABLE_CONTACTS, null, null);
    }

    /** Thêm 40 liên hệ mẫu, dùng để thử giao diện và thao tác SQLite. */
    public int insertSampleContacts() {
        SQLiteDatabase db = helper.getWritableDatabase();
        int inserted = 0;
        String[] classCodes = {"CNTT-K45", "QTKD-K44", "KT-K43", "NN-K45"};
        String sampleTime = "2026-01-01 09:00";

        db.beginTransaction();
        try {
            for (int i = 1; i <= 40; i++) {
                String number = String.format(Locale.ROOT, "%02d", i);
                Contact sample = new Contact(
                        0,
                        "Cựu sinh viên mẫu " + number,
                        classCodes[(i - 1) % classCodes.length],
                        "",
                        "",
                        "cuusinhvien" + number + "@example.invalid",
                        "Đơn vị mẫu",
                        "Dữ liệu thử nghiệm",
                        sampleTime,
                        sampleTime
                );
                if (db.insert(ContactDatabaseHelper.TABLE_CONTACTS, null,
                        toContentValues(sample, true)) != -1) {
                    inserted++;
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return inserted;
    }

    /** Đóng helper khi repository không còn được sử dụng. */
    public void close() {
        helper.close();
    }

    private ContentValues toContentValues(Contact contact, boolean includeCreatedAt) {
        ContentValues values = new ContentValues();
        values.put(ContactDatabaseHelper.COLUMN_NAME, contact.name == null ? "" : contact.name);
        String classCode = contact.classID == null ? "" : contact.classID.trim();
        if (classCode.isEmpty()) values.putNull(ContactDatabaseHelper.COLUMN_CLASS_CODE);
        else values.put(ContactDatabaseHelper.COLUMN_CLASS_CODE, classCode);
        // Mã số liên hệ cũ vẫn nằm ở CLASS_ID; bản ghi mới lưu mã chữ-số ở CLASS_CODE.
        values.putNull(ContactDatabaseHelper.COLUMN_CLASS_ID);
        values.put(ContactDatabaseHelper.COLUMN_PHONE, contact.phone);
        values.put(ContactDatabaseHelper.COLUMN_EMAIL, contact.email);
        values.put(ContactDatabaseHelper.COLUMN_WORKPLACE, contact.workplace);
        values.put(ContactDatabaseHelper.COLUMN_NOTE, contact.note);
        if (includeCreatedAt) {
            values.put(ContactDatabaseHelper.COLUMN_CREATED_AT, contact.addedTime);
        }
        values.put(ContactDatabaseHelper.COLUMN_UPDATED_AT, contact.updatedTime);
        return values;
    }
}
