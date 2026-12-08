
package com.example.danhbcusinhvin;

// Thư viện hỗ trợ hộp thoại xác nhận.
import android.app.AlertDialog;

// Thư viện truyền dữ liệu giữa các Activity.
import android.content.Intent;
import android.os.Bundle;

// Thư viện quản lý menu và giao diện.
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Lớp ContactDetails: quản lý màn hình chi tiết cựu sinh viên.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/ContactDetails.java
 *
 * Chức năng:
 * - Nhận thông tin cựu sinh viên từ MainActivity.
 * - Hiển thị thông tin chi tiết thông qua TextView.
 * - Hỗ trợ chỉnh sửa và xóa liên hệ.
 * - Trả kết quả xử lý về màn hình chính.
 *
 * Liên kết với:
 * - MainActivity.java: truyền dữ liệu và nhận kết quả.
 * - AddEditContact.java: chỉnh sửa thông tin liên hệ.
 * - activity_contact_details.xml: giao diện chi tiết.
 * - contact_details_menu.xml: menu sửa và xóa.
 * - strings.xml: quản lý các chuỗi văn bản.
 */

public class ContactDetails extends AppCompatActivity {

    // Mã yêu cầu dùng để nhận kết quả chỉnh sửa liên hệ.
    private static final int REQUEST_EDIT = 3;

    // Vị trí của liên hệ trong danh sách tại MainActivity.
    private int contactIndex;

    /**
     * Khởi tạo màn hình chi tiết khi Activity được mở.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Liên kết Activity với file giao diện XML.
        setContentView(R.layout.activity_contact_details);

        // Nhận vị trí của liên hệ được chọn từ Intent.
        // Giá trị -1 được sử dụng khi không có dữ liệu.
        contactIndex = getIntent().getIntExtra(
                AddEditContact.EXTRA_INDEX, -1
        );

        // Hiển thị thông tin cựu sinh viên.
        showContact(getIntent());
    }

    /**
     * Khởi tạo menu chức năng trên màn hình chi tiết.
     *
     * Liên kết với:
     * app/src/main/res/menu/contact_details_menu.xml
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        // Nạp các mục menu từ file XML.
        getMenuInflater().inflate(
                R.menu.contact_details_menu, menu
        );

        return true;
    }

    /**
     * Xử lý sự kiện khi người dùng chọn một mục menu.
     */
    @Override
    public boolean onOptionsItemSelected(
            @NonNull MenuItem item) {

        // Kiểm tra người dùng có chọn chức năng sửa hay không.
        if (item.getItemId() == R.id.editContact) {

            // Tạo Intent để mở màn hình chỉnh sửa.
            Intent edit = new Intent(
                    this, AddEditContact.class
            );

            // Sao chép thông tin liên hệ hiện tại
            // sang màn hình chỉnh sửa.
            copyContactExtras(getIntent(), edit);

            // Mở Activity và chờ nhận kết quả chỉnh sửa.
            startActivityForResult(edit, REQUEST_EDIT);

            return true;
        }

        // Kiểm tra người dùng có chọn chức năng xóa hay không.
        if (item.getItemId() == R.id.deleteContact) {

            // Hiển thị hộp thoại xác nhận trước khi xóa.
            confirmDelete();

            return true;
        }

        // Chuyển các sự kiện khác cho lớp cha xử lý.
        return super.onOptionsItemSelected(item);
    }

    /**
     * Nhận kết quả trả về từ AddEditContact.java.
     *
     * Khi người dùng chỉnh sửa và lưu thành công,
     * dữ liệu mới được trả về màn hình chính.
     */
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode, resultCode, data
        );

        // Kiểm tra đúng yêu cầu chỉnh sửa,
        // kết quả thành công và có dữ liệu trả về.
        if (requestCode == REQUEST_EDIT
                && resultCode == RESULT_OK
                && data != null) {

            // Cập nhật thông tin trên giao diện.
            showContact(data);

            // Trả kết quả chỉnh sửa về MainActivity.
            setResult(RESULT_OK, data);

            // Đóng màn hình chi tiết.
            finish();
        }
    }

    /**
     * Nhận dữ liệu từ Intent và hiển thị thông tin
     * cựu sinh viên lên các TextView tương ứng.
     *
     * Các ID TextView được định nghĩa trong:
     * activity_contact_details.xml
     */
    private void showContact(Intent intent) {

        // Đặt họ tên cựu sinh viên làm tiêu đề Activity.
        setTitle(
                intent.getStringExtra(
                        AddEditContact.EXTRA_NAME
                )
        );

        // Hiển thị họ và tên.
        setText(
                R.id.nameTv,
                intent.getStringExtra(
                        AddEditContact.EXTRA_NAME
                )
        );

        // Hiển thị số điện thoại.
        setText(
                R.id.phoneTv,
                intent.getStringExtra(
                        AddEditContact.EXTRA_PHONE
                )
        );

        // Hiển thị địa chỉ email.
        setText(
                R.id.emailTv,
                intent.getStringExtra(
                        AddEditContact.EXTRA_EMAIL
                )
        );

        // Hiển thị nơi công tác.
        setText(
                R.id.WorkplaceTv,
                intent.getStringExtra(
                        AddEditContact.EXTRA_WORKPLACE
                )
        );

        // Hiển thị thông tin mã lớp.
        setText(
                R.id.ClassIDtv,
                intent.getStringExtra(
                        AddEditContact.EXTRA_CLASS_ID
                )
        );

        // Hiển thị mã lớp ở phần hồ sơ phía trên.
        setText(
                R.id.class_IDET,
                intent.getStringExtra(
                        AddEditContact.EXTRA_CLASS_ID
                )
        );

        // Hiển thị thời gian tạo liên hệ.
        setText(
                R.id.addedTimeTv,
                intent.getStringExtra(
                        AddEditContact.EXTRA_ADDED_TIME
                )
        );

        // Hiển thị thời gian cập nhật gần nhất.
        setText(
                R.id.updatedTimeTv,
                intent.getStringExtra(
                        AddEditContact.EXTRA_UPDATED_TIME
                )
        );
    }

    /**
     * Phương thức hỗ trợ gán dữ liệu vào TextView.
     *
     * @param viewId ID của TextView trong file XML.
     * @param value Nội dung cần hiển thị.
     *
     * Nếu dữ liệu null hoặc là chuỗi rỗng,
     * chương trình hiển thị "Chưa cung cấp".
     */
    private void setText(int viewId, String value) {

        // Tìm TextView tương ứng thông qua ID.
        TextView textView = findViewById(viewId);

        // Kiểm tra dữ liệu trước khi hiển thị.
        textView.setText(
                value == null || value.isEmpty()
                        ? getString(R.string.not_provided)
                        : value
        );
    }

    /**
     * Sao chép dữ liệu từ Intent nguồn
     * sang Intent đích.
     *
     * Dùng khi chuyển từ màn hình chi tiết
     * sang màn hình chỉnh sửa liên hệ.
     */
    private void copyContactExtras(
            Intent source, Intent destination) {

        // Sao chép toàn bộ thông tin liên hệ.
        destination.putExtras(source);

        // Truyền vị trí của liên hệ trong danh sách.
        destination.putExtra(
                AddEditContact.EXTRA_INDEX,
                contactIndex
        );
    }

    /**
     * Hiển thị hộp thoại xác nhận xóa liên hệ.
     *
     * Giúp tránh trường hợp người dùng
     * vô tình xóa thông tin cựu sinh viên.
     */
    private void confirmDelete() {

        new AlertDialog.Builder(this)

                // Nội dung thông báo xác nhận xóa.
                .setMessage(
                        R.string.delete_contact_confirm
                )

                // Nút Hủy: đóng hộp thoại, không xóa.
                .setNegativeButton(
                        R.string.cancel, null
                )

                // Nút Xóa: trả yêu cầu xóa về MainActivity.
                .setPositiveButton(
                        R.string.delete,
                        (dialog, which) -> {

                            // Tạo Intent chứa kết quả.
                            Intent result = new Intent();

                            // Truyền vị trí liên hệ cần xóa.
                            result.putExtra(
                                    AddEditContact.EXTRA_INDEX,
                                    contactIndex
                            );

                            // Báo cho MainActivity biết
                            // người dùng đã xác nhận xóa.
                            setResult(
                                    RESULT_FIRST_USER,
                                    result
                            );

                            // Đóng màn hình chi tiết.
                            finish();
                        }
                )

                // Hiển thị hộp thoại.
                .show();
    }
}
