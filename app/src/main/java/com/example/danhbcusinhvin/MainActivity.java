
package com.example.danhbcusinhvin;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * MainActivity: quản lý màn hình chính.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/MainActivity.java
 *
 * Chức năng:
 * - Đọc danh sách cựu sinh viên từ SQLite.
 * - Hiển thị danh sách bằng RecyclerView.
 * - Tìm kiếm theo tên, lớp, điện thoại và email.
 * - Thêm, sửa, xóa và xem chi tiết liên hệ.
 *
 * Liên kết với:
 * - ContactRepository.java: truy xuất SQLite.
 * - ContactDatabaseHelper.java: quản lý database.
 * - ContactAdapter.java: hiển thị dữ liệu.
 * - Contact.java: mô hình dữ liệu.
 * - AddEditContact.java: nhập thông tin.
 * - ContactDetails.java: hiển thị chi tiết.
 * - activity_main.xml: giao diện màn hình chính.
 */

public class MainActivity extends AppCompatActivity
        implements ContactAdapter.Listener {

    // Mã yêu cầu nhận kết quả từ các Activity.
    private static final int REQUEST_ADD_EDIT = 1;
    private static final int REQUEST_DETAILS = 2;

    // Danh sách gốc đọc từ SQLite.
    private final List<Contact> contacts = new ArrayList<>();

    // Danh sách phù hợp với từ khóa tìm kiếm.
    private final List<Contact> filteredContacts =
            new ArrayList<>();

    private ContactAdapter adapter;
    private ContactRepository repository;
    private TextView emptyView;

    // Repository quản lý việc truy xuất cơ sở dữ liệu.
    private ContactRepository repository;

    private String currentQuery = "";

    /**
     * Khởi tạo màn hình chính.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        repository = new ContactRepository(this);
        seedSampleContactsOnce();

        // Kết nối với tầng cơ sở dữ liệu.
        repository = new ContactRepository(this);

        // Ánh xạ các thành phần giao diện.
        RecyclerView recyclerView =
                findViewById(R.id.contactRv);

        emptyView = findViewById(R.id.emptyTv);

        // Hiển thị danh sách theo chiều dọc.
        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new ContactAdapter(this);
        recyclerView.setAdapter(adapter);

        // Đọc dữ liệu SQLite ngay khi mở ứng dụng.
        // Nếu database chưa tồn tại, Android sẽ gọi
        // ContactDatabaseHelper.onCreate().
        // SampleData.seed() sẽ tạo 50 sinh viên mẫu.
        loadContacts();

        FloatingActionButton addContactButton =
                findViewById(R.id.fab);

        // Mở màn hình thêm liên hệ mới.
        addContactButton.setOnClickListener(
                view -> openAddEdit(-1)
        );
    }

    /**
     * Đọc danh sách mới nhất từ SQLite.
     */
    private void loadContacts() {

        try {

            List<Contact> loaded =
                    repository.getAllContacts();

            contacts.clear();
            contacts.addAll(loaded);

            refreshList();

        } catch (Exception e) {

            android.util.Log.e(
                    "MainActivity",
                    "Không thể đọc SQLite",
                    e
            );

            Toast.makeText(
                    this,
                    "Không thể tải dữ liệu",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    /**
     * Khởi tạo menu tìm kiếm.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(
                R.menu.main_top_menu, menu
        );

        MenuItem searchItem =
                menu.findItem(R.id.searchContact);

        SearchView searchView =
                (SearchView) searchItem.getActionView();

        if (searchView != null) {

            // Gợi ý tìm kiếm theo yêu cầu đề bài.
            searchView.setQueryHint(
                    "Tìm theo tên hoặc lớp"
            );

            searchView.setOnQueryTextListener(
                    new SearchView.OnQueryTextListener() {

                        @Override
                        public boolean onQueryTextSubmit(
                                String query) {

                            filterContacts(query);
                            return true;
                        }

                        @Override
                        public boolean onQueryTextChange(
                                String newText) {

                            filterContacts(newText);
                            return true;
                        }
                    }
            );
        }

        return true;
    }

    // Xử lý chức năng xóa tất cả.
    @Override
    public boolean onOptionsItemSelected(
            @NonNull MenuItem item) {

        if (item.getItemId() == R.id.deleteAllContact) {

            confirmDeleteAll();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    /**
     * Mở màn hình thêm hoặc sửa liên hệ.
     */
    private void openAddEdit(int index) {

        Intent intent = new Intent(
                this, AddEditContact.class
        );

        if (index >= 0 && index < contacts.size()) {

            putContactExtras(
                    intent,
                    contacts.get(index),
                    index
            );
        }

        startActivityForResult(
                intent, REQUEST_ADD_EDIT
        );
    }

    /**
     * Mở màn hình chi tiết cựu sinh viên.
     */
    private void openDetails(Contact contact) {

        int index = contacts.indexOf(contact);

        if (index < 0) return;

        Intent intent = new Intent(
                this, ContactDetails.class
        );

        putContactExtras(intent, contact, index);

        startActivityForResult(
                intent, REQUEST_DETAILS
        );
    }

    /**
     * Đóng gói thông tin liên hệ vào Intent.
     *
     * Tên lớp được truyền dưới dạng String để phù hợp
     * với EditText và TextView tại các Activity khác.
     */
    private void putContactExtras(
            Intent intent, Contact contact, int index) {

        intent.putExtra(
                AddEditContact.EXTRA_INDEX, index
        );

        intent.putExtra(
                AddEditContact.EXTRA_NAME, contact.name
        );

        intent.putExtra(
                AddEditContact.EXTRA_PHONE, contact.phone
        );

        intent.putExtra(
                AddEditContact.EXTRA_EMAIL, contact.email
        );

        intent.putExtra(
                AddEditContact.EXTRA_WORKPLACE,
                contact.workplace
        );

        // Truyền tên lớp thay vì khóa ngoại kiểu long.
        intent.putExtra(
                AddEditContact.EXTRA_CLASS_ID,
                contact.className
        );

        intent.putExtra(
                AddEditContact.EXTRA_ADDED_TIME,
                contact.addedTime
        );

        intent.putExtra(
                AddEditContact.EXTRA_UPDATED_TIME,
                contact.updatedTime
        );
    }

    /**
     * Nhận kết quả thêm, sửa hoặc xóa liên hệ.
     */
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode, resultCode, data
        );

        if (data == null) return;

        try {

            if (resultCode == RESULT_OK
                    && (requestCode == REQUEST_ADD_EDIT
                    || requestCode == REQUEST_DETAILS)) {

                int index = data.getIntExtra(
                        AddEditContact.EXTRA_INDEX, -1
                );

                String name = data.getStringExtra(
                        AddEditContact.EXTRA_NAME
                );

                if (name == null) return;

                String updated = data.getStringExtra(
                        AddEditContact.EXTRA_UPDATED_TIME
                );

                String added = data.getStringExtra(
                        AddEditContact.EXTRA_ADDED_TIME
                );

                if (added == null || added.isEmpty()) {
                    added = updated;
                }

                // Xác định đang thêm mới hay chỉnh sửa.
                boolean editing =
                        index >= 0 && index < contacts.size();

                Contact oldContact = editing
                        ? contacts.get(index)
                        : null;

                long id = editing
                        ? oldContact.id
                        : 0;

                // Giữ lại ghi chú của bản ghi cũ.
                String note = editing
                        ? oldContact.note
                        : "";

                // Sử dụng constructor đầy đủ để tránh
                // làm mất mã lớp và nơi công tác.
                Contact contact = new Contact(
                        id,
                        name,
                        -1,

                        valueOrEmpty(
                                data.getStringExtra(
                                        AddEditContact.EXTRA_CLASS_ID
                                )
                        ),

                        valueOrEmpty(
                                data.getStringExtra(
                                        AddEditContact.EXTRA_PHONE
                                )
                        ),

                        valueOrEmpty(
                                data.getStringExtra(
                                        AddEditContact.EXTRA_EMAIL
                                )
                        ),

                        valueOrEmpty(
                                data.getStringExtra(
                                        AddEditContact.EXTRA_WORKPLACE
                                )
                        ),

                        note,
                        valueOrEmpty(added),
                        valueOrEmpty(updated)
                );

                if (editing) {

                    // Cập nhật bản ghi trong SQLite.
                    if (repository.updateContact(contact) != 1) {
                        throw new IllegalStateException(
                                "Không tìm thấy liên hệ cần cập nhật"
                        );
                    }

                } else {

                    // Thêm bản ghi mới vào SQLite.
                    repository.insertContact(contact);
                }

                // Đọc lại dữ liệu sau khi lưu.
                loadContacts();

            } else if (resultCode == RESULT_FIRST_USER
                    && requestCode == REQUEST_DETAILS) {

                int index = data.getIntExtra(
                        AddEditContact.EXTRA_INDEX, -1
                );

                if (index >= 0 && index < contacts.size()) {

                    repository.deleteContact(
                            contacts.get(index).id
                    );

                    loadContacts();
                }
            }

        } catch (Exception e) {

            showDatabaseError(e);
        }
    }

    // Chuyển NULL thành chuỗi rỗng.
    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    /**
     * Chuẩn hóa từ khóa tìm kiếm.
     */
    private void filterContacts(String query) {

        currentQuery = query == null
                ? ""
                : query.trim().toLowerCase(Locale.ROOT);

        refreshList();
    }

    /**
     * Lọc danh sách và cập nhật RecyclerView.
     *
     * Hỗ trợ tìm kiếm theo tên và lớp đúng yêu cầu đề bài.
     * Giữ lại khả năng tìm kiếm theo điện thoại và email.
     */
    private void refreshList() {

        filteredContacts.clear();

        for (Contact contact : contacts) {

            String name = valueOrEmpty(contact.name)
                    .toLowerCase(Locale.ROOT);

            String className = valueOrEmpty(contact.className)
                    .toLowerCase(Locale.ROOT);

            String phone = valueOrEmpty(contact.phone)
                    .toLowerCase(Locale.ROOT);

            String email = valueOrEmpty(contact.email)
                    .toLowerCase(Locale.ROOT);

            if (name.contains(currentQuery)
                    || className.contains(currentQuery)
                    || phone.contains(currentQuery)
                    || email.contains(currentQuery)) {

                filteredContacts.add(contact);
            }
        }

        // Cập nhật danh sách hiển thị.
        if (adapter != null) {
            adapter.submitList(filteredContacts);
        }

        // Xử lý TextView thông báo danh sách trống.
        if (emptyView != null) {

            emptyView.setText(
                    contacts.isEmpty()
                            ? R.string.empty_contacts
                            : R.string.no_search_results
            );

            emptyView.setVisibility(
                    filteredContacts.isEmpty()
                            ? View.VISIBLE
                            : View.GONE
            );
        }
    }

    // Mở màn hình chi tiết.
    @Override
    public void onOpen(Contact contact) {
        openDetails(contact);
    }

    // Mở màn hình chỉnh sửa.
    @Override
    public void onEdit(Contact contact) {
        openAddEdit(contact);
    }

    /**
     * Xóa liên hệ khỏi SQLite sau khi xác nhận.
     */
    @Override
    public void onDelete(Contact contact) {

        new AlertDialog.Builder(this)

                .setMessage(
                        R.string.delete_contact_confirm
                )

                .setNegativeButton(
                        R.string.cancel, null
                )

                .setPositiveButton(
                        R.string.delete,
                        (dialog, which) -> {

                            try {

                                repository.deleteContact(
                                        contact.id
                                );

                                loadContacts();

                            } catch (Exception e) {

                                showDatabaseError(e);
                            }
                        }
                )

                .show();
    }

    /**
     * Mở ứng dụng quay số điện thoại.
     */
    @Override
    public void onDial(Contact contact) {

        String phone = valueOrEmpty(contact.phone);

        if (!phone.isEmpty()) {

            startActivity(
                    new Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse(
                                    "tel:" + Uri.encode(phone)
                            )
                    )
            );

        } else {

            Toast.makeText(
                    this,
                    "Chưa cung cấp số điện thoại",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    /**
     * Xóa toàn bộ liên hệ khỏi SQLite.
     */
    private void confirmDeleteAll() {

        new AlertDialog.Builder(this)

                .setMessage(
                        R.string.delete_all_confirm
                )

                .setNegativeButton(
                        R.string.cancel, null
                )

                .setPositiveButton(
                        R.string.delete,
                        (dialog, which) -> {

                            try {

                                repository.deleteAllContacts();

                                loadContacts();

                            } catch (Exception e) {

                                showDatabaseError(e);
                            }
                        }
                )

                .show();
    }

    // Thông báo lỗi nếu thao tác SQLite thất bại.
    private void showDatabaseError(Exception e) {

        android.util.Log.e(
                "MainActivity",
                "Lỗi thao tác SQLite",
                e
        );

        Toast.makeText(
                this,
                "Không thể cập nhật dữ liệu",
                Toast.LENGTH_LONG
        ).show();
    }

    /**
     * Đóng kết nối database khi Activity bị hủy.
     */
    @Override
    protected void onDestroy() {

        if (repository != null) {
            repository.close();
        }

        super.onDestroy();
    }
}
