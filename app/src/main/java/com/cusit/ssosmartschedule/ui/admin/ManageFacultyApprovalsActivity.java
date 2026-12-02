package com.cusit.ssosmartschedule.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.ScheduleRepository;
import com.google.android.material.appbar.MaterialToolbar;

public class ManageFacultyApprovalsActivity extends AppCompatActivity {

    private ScheduleRepository repository;
    private FacultyApprovalsAdapter adapter;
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

        setContentView(R.layout.activity_manage_faculty_approvals);

        repository = new ScheduleRepository(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerApprovals);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FacultyApprovalsAdapter(user -> {
            repository.approveFaculty(user.id, result -> {
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
            });
        });
        recycler.setAdapter(adapter);

        AppDatabase.getInstance(this).userDao().observePendingFaculty().observe(this, list -> {
            adapter.submitList(list);
            textEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
