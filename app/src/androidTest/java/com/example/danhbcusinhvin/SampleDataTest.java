
package com.example.danhbcusinhvin;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

/**
 * Kiểm thử dữ liệu mẫu SQLite.
 *
 * Chức năng:
 * - Kiểm tra 50 cựu sinh viên.
 * - Kiểm tra 10 lớp học.
 * - Kiểm tra 5 khoa đào tạo.
 * - Kiểm tra quan hệ khóa ngoại.
 * - Kiểm tra dữ liệu không bị nhân đôi.
 *
 * Sử dụng database kiểm thử riêng,
 * không xóa dữ liệu chính của ứng dụng.
 */

@RunWith(AndroidJUnit4.class)
public class SampleDataTest {

    @Test
    public void testSampleData() {

        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        // Tạo môi trường database kiểm thử riêng.
        android.content.ContextWrapper testContext =
                new android.content.ContextWrapper(context) {

                    @Override
                    public java.io.File getDatabasePath(String name) {
                        return super.getDatabasePath("test_" + name);
                    }

                    @Override
                    public SQLiteDatabase openOrCreateDatabase(
                            String name,
                            int mode,
                            SQLiteDatabase.CursorFactory factory) {

                        return super.openOrCreateDatabase(
                                "test_" + name, mode, factory);
                    }

                    @Override
                    public SQLiteDatabase openOrCreateDatabase(
                            String name,
                            int mode,
                            SQLiteDatabase.CursorFactory factory,
                            android.database.DatabaseErrorHandler handler) {

                        return super.openOrCreateDatabase(
                                "test_" + name, mode, factory, handler);
                    }
                };

        // Chỉ xóa database kiểm thử cũ.
        context.deleteDatabase("test_ContatDatabaseHelper.db");

        ContactDatabaseHelper helper =
                new ContactDatabaseHelper(testContext);

        try {

            // Mở database để kích hoạt onCreate().
            SQLiteDatabase db = helper.getWritableDatabase();

            // Kiểm tra số lượng cựu sinh viên.
            assertEquals(50, count(db,
                    "SELECT COUNT(*) FROM CuuSinhVien"));

            // Kiểm tra số lượng lớp.
            assertEquals(10, count(db,
                    "SELECT COUNT(*) FROM Lop"));

            // Kiểm tra số lượng khoa.
            assertEquals(5, count(db,
                    "SELECT COUNT(DISTINCT Department) FROM Lop"));

            // Kiểm tra tất cả sinh viên đều liên kết
            // với một lớp hợp lệ.
            assertEquals(50, count(db,
                    "SELECT COUNT(*) FROM CuuSinhVien c "
                            + "INNER JOIN Lop l "
                            + "ON c.CLASS_ID = l.CLASS_ID"));

            // Đóng và mở lại database.
            helper.close();
            db = helper.getWritableDatabase();

            // Kiểm tra dữ liệu không bị nhân đôi.
            assertEquals(50, count(db,
                    "SELECT COUNT(*) FROM CuuSinhVien"));

            assertEquals(10, count(db,
                    "SELECT COUNT(*) FROM Lop"));

            android.util.Log.i(
                    "SampleDataTest",
                    "PASS: 50 sinh vien, 10 lop, 5 khoa"
            );

        } finally {

            // Giải phóng tài nguyên.
            helper.close();

            // Xóa database kiểm thử, giữ nguyên database chính.
            context.deleteDatabase("test_ContatDatabaseHelper.db");
        }
    }

    // Hàm hỗ trợ đếm số lượng bản ghi.
    private long count(SQLiteDatabase db, String sql) {

        try (Cursor cursor = db.rawQuery(sql, null)) {

            cursor.moveToFirst();

            return cursor.getLong(0);
        }
    }
}

