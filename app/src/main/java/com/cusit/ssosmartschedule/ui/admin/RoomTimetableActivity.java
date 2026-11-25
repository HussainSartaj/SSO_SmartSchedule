package com.cusit.ssosmartschedule.ui.admin;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.model.TimetableItem;
import com.cusit.ssosmartschedule.ui.timetable.TimetableAdapter;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class RoomTimetableActivity extends AppCompatActivity {

    public static final String EXTRA_ROOM_ID = "extra_room_id";
    public static final String EXTRA_ROOM_NAME = "extra_room_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_timetable);

        long roomId = getIntent().getLongExtra(EXTRA_ROOM_ID, -1);
        String roomName = getIntent().getStringExtra(EXTRA_ROOM_NAME);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(roomName != null ? roomName + " Schedule" : "Classroom Schedule");
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView recycler = findViewById(R.id.recyclerRoomTimetable);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        TimetableAdapter adapter = new TimetableAdapter(null); // Read-only for room schedule view
        recycler.setAdapter(adapter);

        View textEmpty = findViewById(R.id.textEmpty);

        if (roomId != -1) {
            AppDatabase.getInstance(this).timetableDao().observeForRoom(roomId).observe(this, items -> {
                List<TimetableItem> list = items == null ? new ArrayList<>() : items;
                adapter.submit(list);
                textEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }
    }
}
