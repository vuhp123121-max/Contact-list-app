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

        // Mở database ở chế độ đọc để truy vấn danh sách, không ghi thay đổi dữ liệu.

        String sql = "SELECT c." + ContactDatabaseHelper.COLUMN_CONTACT_ID + " AS contact_id, "
                + "c." + ContactDatabaseHelper.COLUMN_NAME + " AS contact_name, "
                + "c." + ContactDatabaseHelper.COLUMN_CLASS_ID + " AS class_id, "
                + "l." + ContactDatabaseHelper.COLUMN_CLASS_NAME + " AS class_name, "
                + "l." + ContactDatabaseHelper.COLUMN_COURSE_YEAR + " AS course_year, "
                + "c." + ContactDatabaseHelper.COLUMN_PHONE + " AS phone, "
                + "c." + ContactDatabaseHelper.COLUMN_EMAIL + " AS email, "
                + "c." + ContactDatabaseHelper.COLUMN_WORKPLACE + " AS workplace, "
                + "c." + ContactDatabaseHelper.COLUMN_NOTE + " AS note, "
                + "c." + ContactDatabaseHelper.COLUMN_CREATED_AT + " AS created_at, "
                + "c." + ContactDatabaseHelper.COLUMN_UPDATED_AT + " AS updated_at, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_NAME + " AS job_name, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_WORKPLACE + " AS job_workplace, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_CREATED_AT + " AS job_created_at, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_UPDATED_AT + " AS job_updated_at "
                + "FROM " + ContactDatabaseHelper.TABLE_CONTACTS + " c "
                + "LEFT JOIN " + ContactDatabaseHelper.TABLE_CLASSES + " l ON c."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " = l."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " "
                + "LEFT JOIN " + ContactDatabaseHelper.TABLE_JOBS + " j ON j."
                + ContactDatabaseHelper.COLUMN_JOB_ID + " = (SELECT MAX(j2."
                + ContactDatabaseHelper.COLUMN_JOB_ID + ") FROM "
                + ContactDatabaseHelper.TABLE_JOBS + " j2 WHERE j2."
                + ContactDatabaseHelper.COLUMN_JOB_CONTACT_ID + " = c."
                + ContactDatabaseHelper.COLUMN_CONTACT_ID + ") ORDER BY c."
                + ContactDatabaseHelper.COLUMN_NAME + " COLLATE NOCASE";
        // Câu SELECT lấy liên hệ, ghép tên lớp nếu có và sắp xếp tên không phân biệt hoa thường.

        try (Cursor cursor = db.rawQuery(sql, null)) {
            // Chạy SELECT; tham số null vì câu truy vấn danh sách không có dấu ? cần truyền giá trị.
            while (cursor.moveToNext()) {
                // Duyệt từng dòng kết quả để chuyển dữ liệu SQLite thành đối tượng Contact.
                int classIdColumn = cursor.getColumnIndexOrThrow("class_id");
                String classId = cursor.getString(classIdColumn);
                Contact contact = new Contact(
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
                );
                contact.courseYear = cursor.getString(cursor.getColumnIndexOrThrow("course_year"));
                contact.jobName = cursor.getString(cursor.getColumnIndexOrThrow("job_name"));
                contact.jobWorkplace = cursor.getString(cursor.getColumnIndexOrThrow("job_workplace"));
                contact.jobCreatedAt = cursor.getString(cursor.getColumnIndexOrThrow("job_created_at"));
                contact.jobUpdatedAt = cursor.getString(cursor.getColumnIndexOrThrow("job_updated_at"));
                contacts.add(contact);
            }
        }
        // Trả danh sách Contact đã được tạo từ các dòng trong Cursor.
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
        // Mở database ở chế độ đọc để tìm liên hệ theo ID.
        String sql = "SELECT c." + ContactDatabaseHelper.COLUMN_CONTACT_ID + " AS contact_id, "
                + "c." + ContactDatabaseHelper.COLUMN_NAME + " AS contact_name, "
                + "c." + ContactDatabaseHelper.COLUMN_CLASS_ID + " AS class_id, "
                + "l." + ContactDatabaseHelper.COLUMN_CLASS_NAME + " AS class_name, "
                + "l." + ContactDatabaseHelper.COLUMN_COURSE_YEAR + " AS course_year, "
                + "c." + ContactDatabaseHelper.COLUMN_PHONE + " AS phone, "
                + "c." + ContactDatabaseHelper.COLUMN_EMAIL + " AS email, "
                + "c." + ContactDatabaseHelper.COLUMN_WORKPLACE + " AS workplace, "
                + "c." + ContactDatabaseHelper.COLUMN_NOTE + " AS note, "
                + "c." + ContactDatabaseHelper.COLUMN_CREATED_AT + " AS created_at, "
                + "c." + ContactDatabaseHelper.COLUMN_UPDATED_AT + " AS updated_at, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_NAME + " AS job_name, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_WORKPLACE + " AS job_workplace, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_CREATED_AT + " AS job_created_at, "
                + "j." + ContactDatabaseHelper.COLUMN_JOB_UPDATED_AT + " AS job_updated_at "
                + "FROM " + ContactDatabaseHelper.TABLE_CONTACTS + " c LEFT JOIN "
                + ContactDatabaseHelper.TABLE_CLASSES + " l ON c."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " = l."
                + ContactDatabaseHelper.COLUMN_CLASS_ID + " LEFT JOIN "
                + ContactDatabaseHelper.TABLE_JOBS + " j ON j."
                + ContactDatabaseHelper.COLUMN_JOB_ID + " = (SELECT MAX(j2."
                + ContactDatabaseHelper.COLUMN_JOB_ID + ") FROM "
                + ContactDatabaseHelper.TABLE_JOBS + " j2 WHERE j2."
                + ContactDatabaseHelper.COLUMN_JOB_CONTACT_ID + " = c."
                + ContactDatabaseHelper.COLUMN_CONTACT_ID + ") WHERE c."
                + ContactDatabaseHelper.COLUMN_CONTACT_ID + " = ?";
        // Dấu ? giúp truyền ID riêng, tránh ghép trực tiếp dữ liệu vào câu SQL.

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            // Chạy SELECT với ID được truyền vào vị trí dấu ?.
            if (!cursor.moveToFirst()) return null;
            // Không có dòng nào khớp thì trả về null.
            int classIdColumn = cursor.getColumnIndexOrThrow("class_id");
            Contact contact = new Contact(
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
            contact.courseYear = cursor.getString(cursor.getColumnIndexOrThrow("course_year"));
            contact.jobName = cursor.getString(cursor.getColumnIndexOrThrow("job_name"));
            contact.jobWorkplace = cursor.getString(cursor.getColumnIndexOrThrow("job_workplace"));
            contact.jobCreatedAt = cursor.getString(cursor.getColumnIndexOrThrow("job_created_at"));
            contact.jobUpdatedAt = cursor.getString(cursor.getColumnIndexOrThrow("job_updated_at"));
            return contact;
        }
    }

    /** Thêm liên hệ và trả về MSV mới; trả -1 nếu thao tác thất bại. */
    public long insert(Contact contact) {
        if (contact == null) throw new IllegalArgumentException("contact không được null");
        // Lấy database ở chế độ ghi vì thao tác thêm sẽ thay đổi dữ liệu.
        SQLiteDatabase db = helper.getWritableDatabase();
        // Chuyển Contact thành ContentValues rồi thêm một dòng; kết quả là ID mới hoặc -1 nếu lỗi.
        long id = -1;
        db.beginTransaction();
        try {
            id = db.insert(ContactDatabaseHelper.TABLE_CONTACTS, null, toContentValues(db, contact, true));
            if (id != -1) {
                contact.id = id;
                saveLatestJob(db, contact);
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        return id;
    }

    /** Cập nhật theo MSV; trả về số dòng được cập nhật. */
    public int update(Contact contact) {
        if (contact == null) throw new IllegalArgumentException("contact không được null");
        if (contact.id <= 0) return 0;
        // Lấy database ở chế độ ghi để cập nhật thông tin liên hệ.
        SQLiteDatabase db = helper.getWritableDatabase();
        // Chỉ cập nhật dòng có MSV bằng contact.id; giá trị trả về là số dòng được sửa.
        db.beginTransaction();
        int rows;
        try {
            rows = db.update(ContactDatabaseHelper.TABLE_CONTACTS, toContentValues(db, contact, false),
                    ContactDatabaseHelper.COLUMN_CONTACT_ID + " = ?",
                    new String[]{String.valueOf(contact.id)});
            if (rows > 0) {
                saveLatestJob(db, contact);
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        return rows;
    }

    /** Xóa một liên hệ theo MSV; trả về số dòng được xóa. */
    public int delete(long id) {
        // Lấy database ở chế độ ghi để xóa dữ liệu.
        SQLiteDatabase db = helper.getWritableDatabase();
        // Xóa đúng dòng có MSV bằng id; điều kiện dùng dấu ? để truyền ID an toàn.
        return db.delete(ContactDatabaseHelper.TABLE_CONTACTS,
                ContactDatabaseHelper.COLUMN_CONTACT_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /** Xóa toàn bộ liên hệ; trả về số dòng được xóa. */
    public int deleteAll() {
        // Lấy database ở chế độ ghi để xóa dữ liệu.
        SQLiteDatabase db = helper.getWritableDatabase();
        // Điều kiện null nghĩa là xóa mọi dòng trong bảng liên hệ.
        return db.delete(ContactDatabaseHelper.TABLE_CONTACTS, null, null);
    }

    /** Thêm 50 cựu sinh viên mẫu theo ba mã lớp được yêu cầu. */
    public int insertSampleContacts() {
        // Mở database ở chế độ ghi để thêm các dòng dữ liệu mẫu.
        SQLiteDatabase db = helper.getWritableDatabase();
        int inserted = 0;
        String[] names = {
                "Nguyễn Minh Anh", "Trần Quốc Bảo", "Lê Hoàng Phúc", "Phạm Thu Hà", "Hoàng Gia Huy",
                "Võ Ngọc Mai", "Đặng Thành Đạt", "Bùi Khánh Linh", "Đỗ Đức Anh", "Hồ Thanh Tâm",
                "Nguyễn Nhật Nam", "Trần Thảo Vy", "Lê Tuấn Kiệt", "Phạm Quỳnh Như", "Hoàng Minh Khang",
                "Vũ Hải Yến", "Đặng Hữu Nghĩa", "Bùi Phương Thảo", "Đỗ Anh Tú", "Ngô Bảo Ngọc",
                "Nguyễn Thành Long", "Trần Minh Châu", "Lê Quốc Việt", "Phạm Ngọc Hân", "Hoàng Đức Thịnh",
                "Võ Thanh Trúc", "Đặng Minh Quân", "Bùi Gia Linh", "Đỗ Hoàng Sơn", "Hồ Kim Chi",
                "Nguyễn Hải Đăng", "Trần Ngọc Ánh", "Lê Minh Triết", "Phạm Bảo Trân", "Hoàng Anh Dũng",
                "Vũ Thị Mai", "Đặng Quốc Hưng", "Bùi Thanh Thảo", "Đỗ Gia Bảo", "Ngô Khánh Vy",
                "Nguyễn Phúc An", "Trần Hoài Nam", "Lê Thùy Dương", "Phạm Nhật Minh", "Hoàng Ngọc Lan",
                "Võ Đức Hòa", "Đặng Thùy Linh", "Bùi Quốc Khánh", "Đỗ Minh Tâm", "Hồ Anh Khoa"
        };
        String sampleTime = android.text.format.DateFormat.format(
                "yyyy-MM-dd HH:mm", new java.util.Date()).toString();

        db.beginTransaction();
        // Bắt đầu transaction để dữ liệu mẫu được xử lý như một nhóm.
        try {
            // Dọn đúng bộ mẫu cũ của ứng dụng, không đụng tới dữ liệu người dùng.
            db.delete(ContactDatabaseHelper.TABLE_CONTACTS,
                    ContactDatabaseHelper.COLUMN_EMAIL + " LIKE ?", new String[]{"cuusinhvien%@example.invalid"});
            for (int i = 0; i < names.length; i++) {
                String number = String.format(Locale.ROOT, "%02d", i + 1);
                String classCode = i < 10 ? "KPM64DH" : (i < 30 ? "CNT64DH" : "MMT64DH");
                Contact sample = new Contact(
                        0,
                        names[i],
                        classCode,
                        classCode,
                        "09" + String.format(Locale.ROOT, "%08d", 10000000 + i),
                        "cusu" + number + "@example.com",
                        i % 2 == 0 ? "Công ty TNHH Minh Phát" : "Công ty Cổ phần An Việt",
                        "",
                        sampleTime,
                        sampleTime
                );
                sample.courseYear = "Khóa 64";
                if (db.insert(ContactDatabaseHelper.TABLE_CONTACTS, null,
                        toContentValues(db, sample, true)) != -1) {
                    // Tăng bộ đếm nếu SQLite thêm dòng thành công.
                    inserted++;
                }
            }
            db.setTransactionSuccessful();
            // Đánh dấu transaction hoàn tất thành công để SQLite lưu các dòng đã thêm.
        } finally {
            db.endTransaction();
            // Kết thúc transaction và giải phóng trạng thái giao dịch.
        }
        // Trả số dòng mẫu được thêm thành công.
        return inserted;
    }

    /** Đóng helper khi repository không còn được sử dụng. */
    public void close() {
        // Đóng helper để giải phóng kết nối và tài nguyên SQLite.
        helper.close();
    }

    private ContentValues toContentValues(SQLiteDatabase db, Contact contact, boolean includeCreatedAt) {
        // ContentValues ghép tên cột với giá trị để dùng cho insert/update.
        ContentValues values = new ContentValues();
        values.put(ContactDatabaseHelper.COLUMN_NAME, contact.name == null ? "" : contact.name);
        String classCode = contact.classID == null ? "" : contact.classID.trim();
        if (classCode.isEmpty()) {
            values.putNull(ContactDatabaseHelper.COLUMN_CLASS_ID);
        } else {
            ensureClassExists(db, classCode, contact.className, contact.courseYear);
            values.put(ContactDatabaseHelper.COLUMN_CLASS_ID, classCode);
        }
        values.put(ContactDatabaseHelper.COLUMN_PHONE, contact.phone);
        values.put(ContactDatabaseHelper.COLUMN_EMAIL, contact.email);
        values.put(ContactDatabaseHelper.COLUMN_WORKPLACE, contact.workplace);
        values.put(ContactDatabaseHelper.COLUMN_NOTE, contact.note);
        if (includeCreatedAt) {
            // Chỉ ghi thời gian tạo khi thêm mới; khi sửa thì giữ nguyên thời gian cũ.
            values.put(ContactDatabaseHelper.COLUMN_CREATED_AT, contact.addedTime);
        }
        values.put(ContactDatabaseHelper.COLUMN_UPDATED_AT, contact.updatedTime);
        return values;
    }

    /** Tạo hàng lớp cơ bản nếu mã lớp chưa có để khóa ngoại luôn hợp lệ. */
    private void ensureClassExists(SQLiteDatabase db, String classCode, String className, String courseYear) {
        ContentValues values = new ContentValues();
        values.put(ContactDatabaseHelper.COLUMN_CLASS_ID, classCode);
        values.put(ContactDatabaseHelper.COLUMN_CLASS_NAME,
                className == null || className.trim().isEmpty() ? classCode : className.trim());
        values.put(ContactDatabaseHelper.COLUMN_COURSE_YEAR, courseYear == null ? "" : courseYear.trim());
        int updated = db.update(ContactDatabaseHelper.TABLE_CLASSES, values,
                ContactDatabaseHelper.COLUMN_CLASS_ID + " = ?", new String[]{classCode});
        if (updated == 0) {
            db.insertWithOnConflict(ContactDatabaseHelper.TABLE_CLASSES, null, values,
                    SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    private void saveLatestJob(SQLiteDatabase db, Contact contact) {
        String jobName = contact.jobName == null ? "" : contact.jobName.trim();
        String jobWorkplace = contact.jobWorkplace == null ? "" : contact.jobWorkplace.trim();
        String where = ContactDatabaseHelper.COLUMN_JOB_CONTACT_ID + " = ?";
        String[] args = {String.valueOf(contact.id)};
        long jobId = -1;
        String createdAt = null;
        try (Cursor cursor = db.query(ContactDatabaseHelper.TABLE_JOBS,
                new String[]{ContactDatabaseHelper.COLUMN_JOB_ID, ContactDatabaseHelper.COLUMN_JOB_CREATED_AT},
                where, args, null, null, ContactDatabaseHelper.COLUMN_JOB_ID + " DESC", "1")) {
            if (cursor.moveToFirst()) {
                jobId = cursor.getLong(0);
                createdAt = cursor.getString(1);
            }
        }
        if (jobName.isEmpty() && jobWorkplace.isEmpty()) {
            if (jobId != -1) db.delete(ContactDatabaseHelper.TABLE_JOBS,
                    ContactDatabaseHelper.COLUMN_JOB_ID + " = ?", new String[]{String.valueOf(jobId)});
            return;
        }
        String now = android.text.format.DateFormat.format("yyyy-MM-dd HH:mm", new java.util.Date()).toString();
        ContentValues values = new ContentValues();
        values.put(ContactDatabaseHelper.COLUMN_JOB_CONTACT_ID, contact.id);
        values.put(ContactDatabaseHelper.COLUMN_JOB_NAME, jobName);
        values.put(ContactDatabaseHelper.COLUMN_JOB_WORKPLACE, jobWorkplace);
        values.put(ContactDatabaseHelper.COLUMN_JOB_CREATED_AT,
                createdAt == null || createdAt.isEmpty() ? now : createdAt);
        values.put(ContactDatabaseHelper.COLUMN_JOB_UPDATED_AT, now);
        if (jobId == -1) db.insert(ContactDatabaseHelper.TABLE_JOBS, null, values);
        else db.update(ContactDatabaseHelper.TABLE_JOBS, values,
                ContactDatabaseHelper.COLUMN_JOB_ID + " = ?", new String[]{String.valueOf(jobId)});
    }
}
