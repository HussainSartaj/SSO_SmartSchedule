package com.cusit.ssosmartschedule.ui.admin;

import android.content.Intent;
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
import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

public class ManageClassroomsActivity extends AppCompatActivity {

    private ScheduleRepository repository;
    private ClassroomsAdapter adapter;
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

        setContentView(R.layout.activity_manage_classrooms);

        repository = new ScheduleRepository(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerClassrooms);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ClassroomsAdapter(new ClassroomsAdapter.OnClassroomActionListener() {
            @Override
            public void onRoomClick(Classroom room) {
                Intent intent = new Intent(ManageClassroomsActivity.this, RoomTimetableActivity.class);
                intent.putExtra(RoomTimetableActivity.EXTRA_ROOM_ID, room.id);
                intent.putExtra(RoomTimetableActivity.EXTRA_ROOM_NAME, room.name);
                startActivity(intent);
            }

            @Override
            public void onEdit(Classroom room) {
                showAddEditDialog(room);
            }

            @Override
            public void onDelete(Classroom room) {
                confirmDelete(room);
            }
        });
        recycler.setAdapter(adapter);

        AppDatabase.getInstance(this).classroomDao().observeAll().observe(this, list -> {
            adapter.submitList(list);
            textEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        findViewById(R.id.fabAddClassroom).setOnClickListener(v -> showAddEditDialog(null));
    }

    private void showAddEditDialog(Classroom existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit_classroom, null);
        TextInputEditText editName = view.findViewById(R.id.editName);
        TextInputEditText editCapacity = view.findViewById(R.id.editCapacity);

        if (existing != null) {
            editName.setText(existing.name);
            editCapacity.setText(String.valueOf(existing.capacity));
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? "Add Classroom" : "Edit Classroom")
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_save, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = editName.getText() == null ? "" : editName.getText().toString().trim();
            String capacityStr = editCapacity.getText() == null ? "" : editCapacity.getText().toString().trim();

            if (name.isEmpty() || capacityStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int capacity;
            try {
                capacity = Integer.parseInt(capacityStr);
            } catch (Exception e) {
                Toast.makeText(this, "Invalid seating capacity", Toast.LENGTH_SHORT).show();
                return;
            }

            if (existing == null) {
                repository.addClassroom(name, capacity, result -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    if (result.success) dialog.dismiss();
                });
            } else {
                existing.name = name;
                existing.capacity = capacity;
                repository.updateClassroom(existing, result -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    if (result.success) dialog.dismiss();
                });
            }
        }));
        dialog.show();
    }

    private void confirmDelete(Classroom room) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Classroom?")
                .setMessage("Remove " + room.name + "?")
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (d, w) -> repository.deleteClassroom(room.id))
                .show();
    }
}
