
package com.example.danhbcusinhvin;

// Các thư viện hỗ trợ truyền dữ liệu và xử lý Activity.
import android.content.Intent;
import android.os.Bundle;

// Thư viện hỗ trợ ô nhập liệu.
import android.widget.EditText;

// Các thư viện xử lý ngày giờ.
import android.text.format.DateFormat;
import java.util.Date;

import androidx.appcompat.app.AppCompatActivity;

// Thư viện hỗ trợ nút lưu dạng FloatingActionButton.
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Lớp AddEditContact: quản lý màn hình thêm và sửa liên hệ.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/AddEditContact.java
 *
 * Chức năng:
 * - Nhập thông tin cựu sinh viên mới.
 * - Hiển thị thông tin cũ khi chỉnh sửa liên hệ.
 * - Kiểm tra tính hợp lệ của dữ liệu nhập.
 * - Ghi nhận thời gian cập nhật thông tin.
 * - Trả kết quả về Activity đã gọi.
 *
 * Liên kết với:
 * - MainActivity.java: tiếp nhận dữ liệu thêm hoặc sửa.
 * - ContactDetails.java: mở màn hình chỉnh sửa liên hệ.
 * - activity_add_edit_contact.xml: giao diện nhập liệu.
 * - strings.xml: quản lý nội dung văn bản và thông báo.
 */

public class AddEditContact extends AppCompatActivity {

    // ======================================
    // CÁC KHÓA TRUYỀN DỮ LIỆU QUA INTENT
    // ======================================

    // Khóa truyền họ tên cựu sinh viên.
    static final String EXTRA_NAME = "contact_name";

    // Khóa truyền số điện thoại.
    static final String EXTRA_PHONE = "contact_phone";

    // Khóa truyền địa chỉ email.
    static final String EXTRA_EMAIL = "contact_email";

    // Khóa truyền nơi công tác.
    static final String EXTRA_WORKPLACE = "contact_workplace";

    // Khóa truyền thông tin mã lớp.
    static final String EXTRA_CLASS_ID = "contact_classID";

    // Khóa truyền thời gian tạo liên hệ.
    static final String EXTRA_ADDED_TIME = "contact_added_time";

    // Khóa truyền thời gian cập nhật liên hệ.
    static final String EXTRA_UPDATED_TIME = "contact_updated_time";

    // Khóa truyền vị trí liên hệ trong danh sách.
    static final String EXTRA_INDEX = "contact_index";

    /**
     * Khởi tạo màn hình thêm hoặc chỉnh sửa liên hệ.
     *
     * Phương thức được Android gọi khi Activity được mở.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Khởi tạo các thành phần của Activity.
        super.onCreate(savedInstanceState);

        // Liên kết với giao diện XML.
        setContentView(R.layout.activity_add_edit_contact);

        // ======================================
        // ÁNH XẠ CÁC THÀNH PHẦN GIAO DIỆN
        // ======================================

        // Ô nhập họ và tên.
        EditText nameInput = findViewById(R.id.nameEt);

        // Ô nhập số điện thoại.
        EditText phoneInput = findViewById(R.id.phoneEt);

        // Ô nhập địa chỉ email.
        EditText emailInput = findViewById(R.id.emailEt);

        // Ô nhập nơi công tác.
        EditText workplaceInput = findViewById(R.id.workplaceEt);

        // Ô nhập mã lớp.
        EditText classIDInput = findViewById(R.id.class_IDET);

        // Nút lưu thông tin liên hệ.
        FloatingActionButton saveButton = findViewById(R.id.fab);

        // Nhận vị trí liên hệ được truyền từ Activity trước.
        // Nếu không có vị trí, sử dụng giá trị mặc định -1.
        int index = getIntent().getIntExtra(EXTRA_INDEX, -1);

        // ======================================
        // XÁC ĐỊNH CHẾ ĐỘ THÊM HOẶC CHỈNH SỬA
        // ======================================

        // index >= 0: chỉnh sửa liên hệ đã tồn tại.
        if (index >= 0) {

            // Đặt tiêu đề màn hình chỉnh sửa.
            setTitle(R.string.edit_contact);

            // Hiển thị họ tên hiện tại.
            nameInput.setText(
                    getIntent().getStringExtra(EXTRA_NAME)
            );

            // Hiển thị số điện thoại hiện tại.
            phoneInput.setText(
                    getIntent().getStringExtra(EXTRA_PHONE)
            );

            // Hiển thị địa chỉ email hiện tại.
            emailInput.setText(
                    getIntent().getStringExtra(EXTRA_EMAIL)
            );

            // Hiển thị nơi công tác hiện tại.
            workplaceInput.setText(
                    getIntent().getStringExtra(EXTRA_WORKPLACE)
            );

            // Nhận và hiển thị mã lớp dưới dạng chuỗi.
            classIDInput.setText(
                    getIntent().getStringExtra(EXTRA_CLASS_ID)
            );

        } else {

            // index = -1: thêm liên hệ mới.
            setTitle(R.string.add_contact);
        }

        // ======================================
        // XỬ LÝ SỰ KIỆN NHẤN NÚT LƯU
        // ======================================

        saveButton.setOnClickListener(view -> {

            // Lấy họ tên từ ô nhập liệu.
            // trim() loại bỏ khoảng trắng ở đầu và cuối.
            String name = nameInput.getText()
                    .toString().trim();

            // Kiểm tra trường họ tên bắt buộc.
            if (name.isEmpty()) {

                // Hiển thị thông báo lỗi tại ô nhập họ tên.
                nameInput.setError(
                        getString(R.string.contact_name_required)
                );

                // Đưa con trỏ về ô nhập họ tên.
                nameInput.requestFocus();

                // Dừng xử lý nếu dữ liệu chưa hợp lệ.
                return;
            }

            // Tạo Intent để chứa dữ liệu trả về.
            Intent result = new Intent();

            // Truyền vị trí liên hệ.
            result.putExtra(EXTRA_INDEX, index);

            // Truyền họ và tên.
            result.putExtra(EXTRA_NAME, name);

            // Lấy và truyền số điện thoại.
            result.putExtra(
                    EXTRA_PHONE,
                    phoneInput.getText().toString().trim()
            );

            // Lấy và truyền địa chỉ email.
            result.putExtra(
                    EXTRA_EMAIL,
                    emailInput.getText().toString().trim()
            );

            // Lấy và truyền nơi công tác.
            result.putExtra(
                    EXTRA_WORKPLACE,
                    workplaceInput.getText().toString().trim()
            );

            // Lấy và truyền mã lớp dưới dạng chuỗi.
            result.putExtra(
                    EXTRA_CLASS_ID,
                    classIDInput.getText().toString().trim()
            );

            // Giữ lại thời gian tạo liên hệ nếu đã được cung cấp.
            result.putExtra(
                    EXTRA_ADDED_TIME,
                    getIntent().getStringExtra(EXTRA_ADDED_TIME)
            );

            // Lấy thời gian hiện tại của thiết bị
            // và định dạng thành năm-tháng-ngày giờ:phút.
            result.putExtra(
                    EXTRA_UPDATED_TIME,
                    DateFormat.format(
                            "yyyy-MM-dd HH:mm",
                            new Date()
                    ).toString()
            );

            // Thông báo kết quả nhập liệu thành công
            // và trả dữ liệu về Activity đã gọi.
            setResult(RESULT_OK, result);

            // Đóng màn hình thêm hoặc sửa liên hệ.
            finish();
        });
    }
}
