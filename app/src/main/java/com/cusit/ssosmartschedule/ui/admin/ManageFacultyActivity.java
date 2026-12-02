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
import com.cusit.ssosmartschedule.data.entity.User;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class ManageFacultyActivity extends AppCompatActivity {

    private ScheduleRepository repository;
    private FacultyAdapter adapter;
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

        setContentView(R.layout.activity_manage_faculty);

        repository = new ScheduleRepository(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerFaculty);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FacultyAdapter(new FacultyAdapter.OnFacultyActionListener() {
            @Override
            public void onEdit(User faculty) {
                showAddEditDialog(faculty);
            }

            @Override
            public void onDelete(User faculty) {
                confirmDelete(faculty);
            }
        });
        recycler.setAdapter(adapter);

        AppDatabase.getInstance(this).userDao().observeFaculty().observe(this, list -> {
            adapter.submitList(list);
            textEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        findViewById(R.id.fabAddFaculty).setOnClickListener(v -> showAddEditDialog(null));
    }

    private void showAddEditDialog(User existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit_faculty, null);
        TextInputEditText editName = view.findViewById(R.id.editName);
        TextInputEditText editEmail = view.findViewById(R.id.editEmail);
        TextInputEditText editPassword = view.findViewById(R.id.editPassword);

        if (existing != null) {
            editName.setText(existing.fullName);
            editEmail.setText(existing.email);
            editPassword.setHint("Leave blank to keep password");
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? "Add Faculty Member" : "Edit Faculty Member")
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = editName.getText() == null ? "" : editName.getText().toString().trim();
            String email = editEmail.getText() == null ? "" : editEmail.getText().toString().trim();
            String password = editPassword.getText() == null ? "" : editPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || (existing == null && password.isEmpty())) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (existing == null) {
                repository.addFaculty(name, email, password, result -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    if (result.success) dialog.dismiss();
                });
            } else {
                existing.fullName = name;
                existing.email = email;
                repository.updateFaculty(existing, result -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    if (result.success) dialog.dismiss();
                });
            }
        }));
        dialog.show();
    }

    private void confirmDelete(User faculty) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Faculty?")
                .setMessage("Remove " + faculty.fullName + " (" + faculty.email + ")?")
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (d, w) -> repository.deleteFaculty(faculty.id))
                .show();
    }
}
