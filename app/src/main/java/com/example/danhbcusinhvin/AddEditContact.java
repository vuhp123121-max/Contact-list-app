package com.example.danhbcusinhvin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.text.format.DateFormat;

import java.util.Date;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class AddEditContact extends AppCompatActivity {
    static final String EXTRA_NAME = "contact_name";
    static final String EXTRA_PHONE = "contact_phone";
    static final String EXTRA_EMAIL = "contact_email";
    static final String EXTRA_WORKPLACE = "contact_workplace";

    static final String EXTRA_CLASS_ID = "contact_classID";
    static final String EXTRA_CLASS_NAME = "contact_class_name";
    static final String EXTRA_COURSE_YEAR = "contact_course_year";
    static final String EXTRA_NOTE = "contact_note";
    static final String EXTRA_JOB_NAME = "contact_job_name";
    static final String EXTRA_JOB_WORKPLACE = "contact_job_workplace";
    static final String EXTRA_JOB_CREATED_AT = "contact_job_created_at";
    static final String EXTRA_JOB_UPDATED_AT = "contact_job_updated_at";
    static final String EXTRA_ADDED_TIME = "contact_added_time";
    static final String EXTRA_UPDATED_TIME = "contact_updated_time";
    static final String EXTRA_ID = "contact_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_contact);

        EditText nameInput = findViewById(R.id.nameEt);
        EditText phoneInput = findViewById(R.id.phoneEt);
        EditText emailInput = findViewById(R.id.emailEt);
        EditText workplaceInput = findViewById(R.id.workplaceEt);
        EditText classIDInput = findViewById(R.id.class_IDET);
        EditText classNameInput = findViewById(R.id.classNameEt);
        EditText courseYearInput = findViewById(R.id.courseYearEt);
        EditText noteInput = findViewById(R.id.noteEt);
        EditText jobNameInput = findViewById(R.id.jobNameEt);
        EditText jobWorkplaceInput = findViewById(R.id.jobWorkplaceEt);
        TextView studentIdView = findViewById(R.id.studentIdInputTv);
        TextView jobCreatedAtView = findViewById(R.id.jobCreatedAtInputTv);
        TextView jobUpdatedAtView = findViewById(R.id.jobUpdatedAtInputTv);
        FloatingActionButton saveButton = findViewById(R.id.fab);
        long id = getIntent().getLongExtra(EXTRA_ID, 0);
        studentIdView.setText(id > 0 ? "Mã sinh viên: " + id : "Mã sinh viên: tự tạo khi lưu");

        if (id > 0) {
            setTitle(R.string.edit_contact);
            nameInput.setText(getIntent().getStringExtra(EXTRA_NAME));
            phoneInput.setText(getIntent().getStringExtra(EXTRA_PHONE));
            emailInput.setText(getIntent().getStringExtra(EXTRA_EMAIL));
            workplaceInput.setText(getIntent().getStringExtra(EXTRA_WORKPLACE));
            classIDInput.setText(getIntent().getStringExtra(EXTRA_CLASS_ID));
            classNameInput.setText(getIntent().getStringExtra(EXTRA_CLASS_NAME));
            courseYearInput.setText(getIntent().getStringExtra(EXTRA_COURSE_YEAR));
            noteInput.setText(getIntent().getStringExtra(EXTRA_NOTE));
            jobNameInput.setText(getIntent().getStringExtra(EXTRA_JOB_NAME));
            jobWorkplaceInput.setText(getIntent().getStringExtra(EXTRA_JOB_WORKPLACE));
            String jobCreatedAt = getIntent().getStringExtra(EXTRA_JOB_CREATED_AT);
            String jobUpdatedAt = getIntent().getStringExtra(EXTRA_JOB_UPDATED_AT);
            jobCreatedAtView.setText("Created at: "
                    + (jobCreatedAt == null || jobCreatedAt.isEmpty()
                    ? "chưa có dữ liệu" : jobCreatedAt));
            jobUpdatedAtView.setText("Update at: sẽ cập nhật khi lưu"
                    + (jobUpdatedAt == null || jobUpdatedAt.isEmpty() ? "" : " (" + jobUpdatedAt + ")"));
        } else {
            setTitle(R.string.add_contact);
        }

        saveButton.setOnClickListener(view -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                nameInput.setError(getString(R.string.contact_name_required));
                nameInput.requestFocus();
                return;
            }

            Intent result = new Intent();
            result.putExtra(EXTRA_ID, id);
            result.putExtra(EXTRA_NAME, name);
            result.putExtra(EXTRA_PHONE, phoneInput.getText().toString().trim());
            result.putExtra(EXTRA_EMAIL, emailInput.getText().toString().trim());
            result.putExtra(EXTRA_WORKPLACE, workplaceInput.getText().toString().trim());
            result.putExtra(EXTRA_CLASS_ID, classIDInput.getText().toString().trim());
            result.putExtra(EXTRA_CLASS_NAME, classNameInput.getText().toString().trim());
            result.putExtra(EXTRA_COURSE_YEAR, courseYearInput.getText().toString().trim());
            result.putExtra(EXTRA_NOTE, noteInput.getText().toString().trim());
            result.putExtra(EXTRA_JOB_NAME, jobNameInput.getText().toString().trim());
            result.putExtra(EXTRA_JOB_WORKPLACE, jobWorkplaceInput.getText().toString().trim());
            result.putExtra(EXTRA_JOB_CREATED_AT, getIntent().getStringExtra(EXTRA_JOB_CREATED_AT));
            result.putExtra(EXTRA_JOB_UPDATED_AT, DateFormat.format("yyyy-MM-dd HH:mm", new Date()).toString());
            result.putExtra(EXTRA_ADDED_TIME, getIntent().getStringExtra(EXTRA_ADDED_TIME));
            result.putExtra(EXTRA_UPDATED_TIME, DateFormat.format("yyyy-MM-dd HH:mm", new Date()).toString());
            setResult(RESULT_OK, result);
            finish();
        });
    }
}
