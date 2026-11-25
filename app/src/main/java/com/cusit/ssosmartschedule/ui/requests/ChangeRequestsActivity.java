package com.cusit.ssosmartschedule.ui.requests;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.core.AppExecutors;
import com.cusit.ssosmartschedule.core.SessionManager;
import com.cusit.ssosmartschedule.core.TimeFormat;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.ScheduleRepository;
import com.cusit.ssosmartschedule.data.entity.ChangeRequest;
import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.ChangeRequest;
import com.cusit.ssosmartschedule.data.model.ChangeRequestItem;
import com.cusit.ssosmartschedule.data.model.TimetableItem;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class ChangeRequestsActivity extends AppCompatActivity {

    private ScheduleRepository repository;
    private SessionManager session;
    private ChangeRequestsAdapter adapter;
    private View textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_requests);

        session = new SessionManager(this);
        repository = new ScheduleRepository(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerRequests);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ChangeRequestsAdapter(item -> {
            if (session.isAdmin() && ChangeRequest.STATUS_PENDING.equalsIgnoreCase(item.status)) {
                showReviewDialog(item);
            }
        });
        recycler.setAdapter(adapter);

        AppDatabase db = AppDatabase.getInstance(this);
        if (session.isAdmin()) {
            db.changeRequestDao().observeAll().observe(this, this::updateList);
        } else {
            db.changeRequestDao().observeForFaculty(session.getUserId()).observe(this, this::updateList);
        }

        FloatingActionButton fab = findViewById(R.id.fabCreateRequest);
        if (session.isAdmin()) {
            fab.setVisibility(View.GONE);
        } else {
            fab.setOnClickListener(v -> loadFacultyClassesAndShowDialog());
        }
    }

    private void updateList(List<ChangeRequestItem> list) {
        adapter.submitList(list);
        textEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadFacultyClassesAndShowDialog() {
        AppExecutors.db().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            List<TimetableItem> myClasses = db.timetableDao().getAllItemsDirect();
            List<TimetableItem> filtered = new ArrayList<>();
            for (TimetableItem item : myClasses) {
                if (item.facultyName.equalsIgnoreCase(session.getFullName())) {
                    filtered.add(item);
                }
            }
            List<Classroom> rooms = db.classroomDao().getAll();

            AppExecutors.main().execute(() -> {
                if (filtered.isEmpty()) {
                    Toast.makeText(this, "You have no assigned classes to reschedule.", Toast.LENGTH_LONG).show();
                    return;
                }
                showCreateDialog(filtered, rooms);
            });
        });
    }

    private void showCreateDialog(List<TimetableItem> classes, List<Classroom> rooms) {
        View view = getLayoutInflater().inflate(R.layout.dialog_create_change_request, null);

        MaterialAutoCompleteTextView dropClass = view.findViewById(R.id.dropClass);
        MaterialAutoCompleteTextView dropRequestedDay = view.findViewById(R.id.dropRequestedDay);
        MaterialAutoCompleteTextView dropRequestedRoom = view.findViewById(R.id.dropRequestedRoom);
        MaterialButton buttonReqStart = view.findViewById(R.id.buttonReqStart);
        MaterialButton buttonReqEnd = view.findViewById(R.id.buttonReqEnd);
        TextInputEditText editReason = view.findViewById(R.id.editReason);

        int[] selected = new int[3]; // classIndex, dayIndex, roomIndex
        int[] time = {9 * 60, 10 * 60 + 30};

        List<String> classLabels = new ArrayList<>();
        for (TimetableItem item : classes) {
            classLabels.add(item.courseCode + " (" + item.section + ") - " + TimeFormat.dayName(this, item.dayOfWeek));
        }

        List<String> dayLabels = new ArrayList<>();
        for (int d = 1; d <= 6; d++) {
            dayLabels.add(TimeFormat.dayName(this, d));
        }

        List<String> roomLabels = new ArrayList<>();
        for (Classroom r : rooms) {
            roomLabels.add(r.name);
        }

        setupDropdown(dropClass, classLabels, selected, 0);
        setupDropdown(dropRequestedDay, dayLabels, selected, 1);
        setupDropdown(dropRequestedRoom, roomLabels, selected, 2);

        Runnable refreshTimes = () -> {
            buttonReqStart.setText("Start: " + TimeFormat.minutes(time[0]));
            buttonReqEnd.setText("End: " + TimeFormat.minutes(time[1]));
        };
        refreshTimes.run();

        buttonReqStart.setOnClickListener(v -> pickTime(time, 0, refreshTimes));
        buttonReqEnd.setOnClickListener(v -> pickTime(time, 1, refreshTimes));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("New Change Request")
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton("Submit Request", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String reason = editReason.getText() == null ? "" : editReason.getText().toString().trim();
            if (reason.isEmpty()) {
                Toast.makeText(this, "Please state a reason for rescheduling.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (time[1] <= time[0]) {
                Toast.makeText(this, "End time must be after start time.", Toast.LENGTH_SHORT).show();
                return;
            }

            TimetableItem selectedClass = classes.get(selected[0]);
            Classroom selectedRoom = rooms.get(selected[2]);

            ChangeRequest req = new ChangeRequest();
            req.timetableEntryId = selectedClass.id;
            req.facultyId = session.getUserId();
            req.requestedDay = selected[1] + 1;
            req.requestedStartMinute = time[0];
            req.requestedEndMinute = time[1];
            req.requestedClassroomId = selectedRoom.id;
            req.reason = reason;

            repository.submitChangeRequest(req, result -> {
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
                if (result.success) dialog.dismiss();
            });
        }));
        dialog.show();
    }

    private void showReviewDialog(ChangeRequestItem item) {
        View view = getLayoutInflater().inflate(R.layout.dialog_review_request, null);
        TextView textDetails = view.findViewById(R.id.textRequestDetails);
        TextInputEditText editRemark = view.findViewById(R.id.editAdminRemark);

        String details = "Faculty: " + item.facultyName + "\n"
                + "Course: " + item.courseCode + " (" + item.currentSection + ")\n"
                + "Requested Change: " + TimeFormat.dayName(this, item.requestedDayOfWeek) + " "
                + TimeFormat.minutes(item.requestedStartMinute) + "-" + TimeFormat.minutes(item.requestedEndMinute)
                + " @ " + item.requestedRoomName + "\n\n"
                + "Reason: " + item.reason;

        textDetails.setText(details);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Review Change Request")
                .setView(view)
                .setNeutralButton(R.string.dialog_cancel, null)
                .setNegativeButton("Reject", (d, w) -> {
                    String remark = editRemark.getText() == null ? "" : editRemark.getText().toString().trim();
                    repository.rejectChangeRequest(item.id, remark, result ->
                            Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show());
                })
                .setPositiveButton("Approve", (d, w) -> {
                    String remark = editRemark.getText() == null ? "" : editRemark.getText().toString().trim();
                    repository.approveChangeRequest(item.id, remark, result ->
                            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show());
                })
                .show();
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
