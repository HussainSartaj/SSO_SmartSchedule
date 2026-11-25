package com.cusit.ssosmartschedule.ui.timetable;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.core.SessionManager;
import com.cusit.ssosmartschedule.core.TimeFormat;
import com.cusit.ssosmartschedule.data.ScheduleRepository;
import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.TimetableEntry;
import com.cusit.ssosmartschedule.data.entity.User;
import com.cusit.ssosmartschedule.data.model.TimetableItem;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class TimetableActivity extends AppCompatActivity {

    private ScheduleRepository repository;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            finish();
            return;
        }
        repository = new ScheduleRepository(this);
        boolean isAdmin = session.isAdmin();

        setContentView(R.layout.activity_timetable);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TimetableAdapter adapter = new TimetableAdapter(isAdmin ? this::confirmDelete : null);
        RecyclerView recycler = findViewById(R.id.recyclerTimetable);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        View empty = findViewById(R.id.textEmpty);
        TimetableViewModel viewModel = new ViewModelProvider(this).get(TimetableViewModel.class);
        viewModel.getItems().observe(this, items -> {
            List<TimetableItem> list = items == null ? new ArrayList<>() : items;
            adapter.submit(list);
            empty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        if (isAdmin) {
            fab.setOnClickListener(v -> repository.loadFormData(this::showAddDialog));
        } else {
            fab.setVisibility(View.GONE);
        }
    }

    private void confirmDelete(TimetableItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_entry_title)
                .setMessage(getString(R.string.delete_entry_message_format, item.courseCode, item.section))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_delete, (d, w) -> repository.deleteEntry(item.id))
                .show();
    }

    private void showAddDialog(ScheduleRepository.FormData data) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (data.isEmpty()) {
            Toast.makeText(this, R.string.error_no_resources, Toast.LENGTH_LONG).show();
            return;
        }

        View view = getLayoutInflater().inflate(R.layout.dialog_add_entry, null);
        int[] selected = new int[4]; // course, faculty, room, day
        int[] time = {9 * 60, 10 * 60 + 30};

        List<String> courseLabels = new ArrayList<>();
        for (Course c : data.courses) {
            courseLabels.add(getString(R.string.item_title_format, c.code, c.title));
        }
        List<String> facultyLabels = new ArrayList<>();
        for (User u : data.faculty) {
            facultyLabels.add(u.fullName);
        }
        List<String> roomLabels = new ArrayList<>();
        for (Classroom r : data.rooms) {
            roomLabels.add(r.name);
        }
        List<String> dayLabels = new ArrayList<>();
        for (int d = 1; d <= 6; d++) {
            dayLabels.add(TimeFormat.dayName(this, d));
        }

        setupDropdown(view.findViewById(R.id.dropCourse), courseLabels, selected, 0);
        setupDropdown(view.findViewById(R.id.dropFaculty), facultyLabels, selected, 1);
        setupDropdown(view.findViewById(R.id.dropRoom), roomLabels, selected, 2);
        setupDropdown(view.findViewById(R.id.dropDay), dayLabels, selected, 3);

        MaterialButton buttonStart = view.findViewById(R.id.buttonStart);
        MaterialButton buttonEnd = view.findViewById(R.id.buttonEnd);
        Runnable refreshTimes = () -> {
            buttonStart.setText(getString(R.string.field_start_format, TimeFormat.minutes(time[0])));
            buttonEnd.setText(getString(R.string.field_end_format, TimeFormat.minutes(time[1])));
        };
        refreshTimes.run();
        buttonStart.setOnClickListener(v -> pickTime(time, 0, refreshTimes));
        buttonEnd.setOnClickListener(v -> pickTime(time, 1, refreshTimes));

        TextInputLayout tilSection = view.findViewById(R.id.tilSection);
        TextInputEditText editSection = view.findViewById(R.id.editSection);
        TextView textError = view.findViewById(R.id.textDialogError);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.timetable_add_title)
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.dialog_save, null)
                .create();

        // Override the click so the dialog stays open when validation or a conflict fails.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            tilSection.setError(null);
            textError.setVisibility(View.GONE);

            String section = editSection.getText() == null ? "" : editSection.getText().toString().trim();
            if (section.isEmpty()) {
                tilSection.setError(getString(R.string.error_section_required));
                return;
            }
            if (time[1] <= time[0]) {
                textError.setText(R.string.error_time_order);
                textError.setVisibility(View.VISIBLE);
                return;
            }

            TimetableEntry entry = new TimetableEntry();
            entry.courseId = data.courses.get(selected[0]).id;
            entry.facultyId = data.faculty.get(selected[1]).id;
            entry.classroomId = data.rooms.get(selected[2]).id;
            entry.dayOfWeek = selected[3] + 1;
            entry.startMinute = time[0];
            entry.endMinute = time[1];
            entry.section = section;

            repository.addEntry(entry, result -> {
                if (result.success) {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    textError.setText(result.message);
                    textError.setVisibility(View.VISIBLE);
                }
            });
        }));
        dialog.show();
    }

    private void setupDropdown(MaterialAutoCompleteTextView view, List<String> labels, int[] selected, int index) {
        view.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        view.setText(labels.get(0), false);
        view.setOnItemClickListener((parent, v, position, id) -> selected[index] = position);
    }

    private void pickTime(int[] time, int index, Runnable onChanged) {
        new TimePickerDialog(this, (picker, hour, minute) -> {
            time[index] = hour * 60 + minute;
            onChanged.run();
        }, time[index] / 60, time[index] % 60, false).show();
    }
}
