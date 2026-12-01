package com.cusit.ssosmartschedule.ui.assistant;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.core.AppExecutors;
import com.cusit.ssosmartschedule.core.SessionManager;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.User;
import com.cusit.ssosmartschedule.data.model.TimetableItem;
import com.cusit.ssosmartschedule.domain.OfflineAssistantEngine;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class AssistantActivity extends AppCompatActivity {

    private SessionManager session;
    private ChatAdapter chatAdapter;
    private RecyclerView recyclerChat;
    private ChipGroup chipGroupSuggestions;
    private TextInputEditText editQuery;

    private List<TimetableItem> cachedItems;
    private List<Course> cachedCourses;
    private List<Classroom> cachedRooms;
    private List<User> cachedFaculty;
    private User currentUser;

    private final OfflineAssistantEngine.AssistantContext assistantContext = new OfflineAssistantEngine.AssistantContext();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assistant);

        session = new SessionManager(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerChat = findViewById(R.id.recyclerChat);
        chipGroupSuggestions = findViewById(R.id.chipGroupSuggestions);
        editQuery = findViewById(R.id.editQuery);

        chatAdapter = new ChatAdapter();
        recyclerChat.setLayoutManager(new LinearLayoutManager(this));
        recyclerChat.setAdapter(chatAdapter);

        findViewById(R.id.buttonSend).setOnClickListener(v -> {
            String text = editQuery.getText() == null ? "" : editQuery.getText().toString().trim();
            if (!text.isEmpty()) {
                submitQuery(text);
                editQuery.setText("");
            }
        });

        loadDataAndWelcome();
    }

    private void loadDataAndWelcome() {
        AppExecutors.db().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            cachedItems = db.timetableDao().getAllItemsDirect();
            cachedCourses = db.courseDao().getAll();
            cachedRooms = db.classroomDao().getAll();
            cachedFaculty = db.userDao().getAll();
            currentUser = db.userDao().findByEmail(session.getEmail());

            AppExecutors.main().execute(() -> {
                OfflineAssistantEngine.AssistantResponse initial = OfflineAssistantEngine.processQuery(
                        "", currentUser, cachedItems, cachedCourses, cachedRooms, cachedFaculty, assistantContext);
                addAssistantReply(initial);
            });
        });
    }

    private void submitQuery(String queryText) {
        chatAdapter.addMessage(new ChatAdapter.ChatMessage(queryText, true));
        recyclerChat.smoothScrollToPosition(chatAdapter.getItemCount() - 1);

        AppExecutors.db().execute(() -> {
            OfflineAssistantEngine.AssistantResponse response = OfflineAssistantEngine.processQuery(
                    queryText, currentUser, cachedItems, cachedCourses, cachedRooms, cachedFaculty, assistantContext);

            AppExecutors.main().execute(() -> addAssistantReply(response));
        });
    }

    private void addAssistantReply(OfflineAssistantEngine.AssistantResponse response) {
        chatAdapter.addMessage(new ChatAdapter.ChatMessage(response.reply, false));
        recyclerChat.smoothScrollToPosition(chatAdapter.getItemCount() - 1);

        chipGroupSuggestions.removeAllViews();
        if (response.suggestions != null) {
            for (String suggestion : response.suggestions) {
                Chip chip = new Chip(this);
                chip.setText(suggestion);
                chip.setOnClickListener(v -> submitQuery(suggestion));
                chipGroupSuggestions.addView(chip);
            }
        }
    }
}
