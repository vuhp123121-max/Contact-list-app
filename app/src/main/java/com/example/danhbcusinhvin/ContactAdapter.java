package com.example.danhbcusinhvin;

// Các thư viện hỗ trợ xây dựng và xử lý giao diện.
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

// Các thư viện hỗ trợ RecyclerView.
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

// Các thư viện quản lý danh sách dữ liệu.
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp ContactAdapter: bộ chuyển đổi dữ liệu cựu sinh viên.
 *
 * Đường dẫn:
 * app/src/main/java/com/example/danhbcusinhvin/ContactAdapter.java
 *
 * Chức năng:
 * - Kết nối danh sách cựu sinh viên với RecyclerView.
 * - Hiển thị họ tên của từng cựu sinh viên.
 * - Tiếp nhận các thao tác xem, sửa, xóa và gọi điện.
 * - Cập nhật giao diện khi danh sách dữ liệu thay đổi.
 *
 * Liên kết với:
 * - Contact.java: cung cấp đối tượng dữ liệu cựu sinh viên.
 * - MainActivity.java: cung cấp danh sách và xử lý sự kiện.
 * - row_contact_item.xml: giao diện của từng liên hệ.
 * - activity_main.xml: chứa RecyclerView hiển thị danh sách.
 */

final class ContactAdapter
        extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    /**
     * Interface Listener định nghĩa các sự kiện
     * mà người dùng có thể thực hiện trên một liên hệ.
     *
     * MainActivity.java triển khai Interface này
     * để xử lý các chức năng tương ứng.
     */
    interface Listener {

        // Mở màn hình chi tiết cựu sinh viên.
        void onOpen(Contact contact);

        // Mở màn hình chỉnh sửa thông tin.
        void onEdit(Contact contact);

        // Thực hiện chức năng xóa liên hệ.
        void onDelete(Contact contact);

        // Thực hiện chức năng gọi điện.
        void onDial(Contact contact);
    }

    // Danh sách các đối tượng Contact cần hiển thị.
    private final List<Contact> contacts = new ArrayList<>();

    // Đối tượng tiếp nhận và xử lý sự kiện từ giao diện.
    private final Listener listener;

    /**
     * Constructor của ContactAdapter.
     *
     * Nhận Listener từ MainActivity để chuyển tiếp
     * các thao tác của người dùng về màn hình chính.
     */
    ContactAdapter(Listener listener) {
        this.listener = listener;
    }

    /**
     * Cập nhật danh sách cựu sinh viên.
     *
     * Được gọi từ hàm refreshList() trong MainActivity.java
     * khi dữ liệu thay đổi hoặc khi người dùng tìm kiếm.
     */
    void submitList(List<Contact> items) {

        // Xóa dữ liệu cũ trong Adapter.
        contacts.clear();

        // Thêm toàn bộ dữ liệu mới vào danh sách.
        contacts.addAll(items);

        // Thông báo cho RecyclerView cập nhật giao diện.
        notifyDataSetChanged();
    }

    /**
     * Khởi tạo giao diện cho một phần tử trong RecyclerView.
     *
     * Liên kết với file:
     * app/src/main/res/layout/row_contact_item.xml
     */
    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        // Chuyển giao diện XML thành đối tượng View.
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_contact_item, parent, false);

        // Tạo ViewHolder để quản lý các thành phần giao diện.
        return new ContactViewHolder(view);
    }

    /**
     * Gán dữ liệu của một cựu sinh viên vào giao diện.
     *
     * RecyclerView gọi phương thức này khi cần hiển thị
     * hoặc cập nhật một phần tử trong danh sách.
     */
    @Override
    public void onBindViewHolder(
            @NonNull ContactViewHolder holder, int position) {

        // Lấy đối tượng Contact tại vị trí hiện tại.
        Contact contact = contacts.get(position);

        // Hiển thị họ tên cựu sinh viên lên TextView.
        holder.name.setText(contact.name);

        // Khi chọn một liên hệ, chuyển sự kiện về MainActivity
        // để mở màn hình ContactDetails.java.
        holder.main.setOnClickListener(
                view -> listener.onOpen(contact)
        );

        // Khi nhấn Sửa, chuyển sự kiện về MainActivity
        // để mở màn hình AddEditContact.java.
        holder.edit.setOnClickListener(
                view -> listener.onEdit(contact)
        );

        // Khi nhấn Xóa, yêu cầu MainActivity xử lý xóa liên hệ.
        holder.delete.setOnClickListener(
                view -> listener.onDelete(contact)
        );

        // Khi nhấn biểu tượng điện thoại,
        // yêu cầu MainActivity mở ứng dụng quay số.
        holder.dial.setOnClickListener(
                view -> listener.onDial(contact)
        );
    }

    /**
     * Trả về tổng số phần tử trong danh sách.
     *
     * RecyclerView sử dụng giá trị này để xác định
     * số lượng liên hệ cần hiển thị.
     */
    @Override
    public int getItemCount() {
        return contacts.size();
    }

    /**
     * Lớp ContactViewHolder quản lý các thành phần
     * giao diện của một liên hệ trong RecyclerView.
     *
     * Việc sử dụng ViewHolder giúp tái sử dụng giao diện,
     * hạn chế việc tìm kiếm View nhiều lần khi cuộn danh sách.
     *
     * Liên kết trực tiếp với row_contact_item.xml
     * thông qua các ID được khai báo trong XML.
     */
    static final class ContactViewHolder
            extends RecyclerView.ViewHolder {

        // Khu vực hiển thị thông tin liên hệ.
        final View main;

        // TextView hiển thị họ tên cựu sinh viên.
        final TextView name;

        // TextView thực hiện chức năng chỉnh sửa.
        final TextView edit;

        // TextView thực hiện chức năng xóa.
        final TextView delete;

        // Thành phần giao diện thực hiện chức năng gọi điện.
        final View dial;

        /**
         * Constructor của ContactViewHolder.
         *
         * Ánh xạ các thành phần giao diện XML
         * sang các biến Java bằng findViewById().
         */
        ContactViewHolder(@NonNull View itemView) {

            // Khởi tạo ViewHolder của RecyclerView.
            super(itemView);

            // Ánh xạ vùng chứa thông tin liên hệ.
            main = itemView.findViewById(R.id.mainLayout);

            // Ánh xạ TextView hiển thị họ tên.
            name = itemView.findViewById(R.id.contact_name);

            // Ánh xạ TextView Sửa.
            edit = itemView.findViewById(R.id.contact_edit);

            // Ánh xạ TextView Xóa.
            delete = itemView.findViewById(R.id.contact_delete);

            // Ánh xạ biểu tượng gọi điện.
            dial = itemView.findViewById(R.id.contact_number_dial);
        }
    }
}
