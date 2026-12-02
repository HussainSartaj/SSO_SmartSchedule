package com.cusit.ssosmartschedule.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.ScheduleRepository;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class ManageCoursesActivity extends AppCompatActivity {

    private ScheduleRepository repository;
    private CoursesAdapter adapter;
    private View textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        com.cusit.ssosmartschedule.core.SessionManager session = new com.cusit.ssosmartschedule.core.SessionManager(this);
        if (!session.isLoggedIn() || !session.isAdmin()) {
            Toast.makeText(this, "Access denied: Administrator privileges required.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_courses);

        repository = new ScheduleRepository(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerCourses);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CoursesAdapter(new CoursesAdapter.OnCourseActionListener() {
            @Override
            public void onEdit(Course course) {
                showAddEditDialog(course);
            }

            @Override
            public void onDelete(Course course) {
                confirmDelete(course);
            }
        });
        recycler.setAdapter(adapter);

        AppDatabase.getInstance(this).courseDao().observeAll().observe(this, list -> {
            adapter.submitList(list);
            textEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        findViewById(R.id.fabAddCourse).setOnClickListener(v -> showAddEditDialog(null));
    }

    private void showAddEditDialog(Course existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit_course, null);
        TextInputEditText editCode = view.findViewById(R.id.editCode);
        TextInputEditText editTitle = view.findViewById(R.id.editTitle);
        TextInputEditText editCredits = view.findViewById(R.id.editCredits);

        if (existing != null) {
            editCode.setText(existing.code);
            editTitle.setText(existing.title);
            editCredits.setText(String.valueOf(existing.creditHours));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? "Add Course" : "Edit Course")
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String code = editCode.getText() == null ? "" : editCode.getText().toString().trim();
            String title = editTitle.getText() == null ? "" : editTitle.getText().toString().trim();
            String creditsStr = editCredits.getText() == null ? "" : editCredits.getText().toString().trim();

            if (code.isEmpty() || title.isEmpty() || creditsStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int credits;
            try {
                credits = Integer.parseInt(creditsStr);
            } catch (Exception e) {
                Toast.makeText(this, "Invalid credit hours", Toast.LENGTH_SHORT).show();
                return;
            }

            if (existing == null) {
                repository.addCourse(code, title, credits, result -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    if (result.success) dialog.dismiss();
                });
            } else {
                existing.code = code;
                existing.title = title;
                existing.creditHours = credits;
                repository.updateCourse(existing, result -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    if (result.success) dialog.dismiss();
                });
            }
        }));
        dialog.show();
    }

    private void confirmDelete(Course course) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Course?")
                .setMessage("Remove " + course.code + " (" + course.title + ")?")
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (d, w) -> repository.deleteCourse(course.id))
                .show();
    }
}
