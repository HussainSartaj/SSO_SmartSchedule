package com.cusit.ssosmartschedule.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.LiveData;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.core.SessionManager;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.sync.SyncManager;
import com.cusit.ssosmartschedule.data.sync.SyncWorker;
import com.cusit.ssosmartschedule.ui.admin.ManageClassroomsActivity;
import com.cusit.ssosmartschedule.ui.admin.ManageCoursesActivity;
import com.cusit.ssosmartschedule.ui.admin.ManageFacultyActivity;
import com.cusit.ssosmartschedule.ui.assistant.AssistantActivity;
import com.cusit.ssosmartschedule.ui.auth.LoginActivity;
import com.cusit.ssosmartschedule.ui.generator.AutoGeneratorActivity;
import com.cusit.ssosmartschedule.ui.notifications.NotificationsActivity;
import com.cusit.ssosmartschedule.ui.requests.ChangeRequestsActivity;
import com.cusit.ssosmartschedule.ui.timetable.TimetableActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private SessionManager session;
    private SyncManager syncManager;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TextView textSyncStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            goToLogin();
            return;
        }

        syncManager = new SyncManager(this);
        SyncWorker.schedulePeriodicSync(this);

        setContentView(R.layout.activity_main);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        textSyncStatus = findViewById(R.id.textSyncStatus);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        bindHeader();
        bindStats();
        bindNavigation();
        bindButtons();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void bindHeader() {
        String name = session.getFullName();
        String welcome = getString(R.string.welcome_format, name);

        ((TextView) findViewById(R.id.textRole)).setText(roleLabel());
        ((TextView) findViewById(R.id.textWelcome)).setText(welcome);
        ((TextView) findViewById(R.id.textSectionTitle)).setText(
                session.isAdmin() ? R.string.dashboard_admin_title : R.string.dashboard_faculty_title);

        View header = navigationView.getHeaderView(0);
        ((TextView) header.findViewById(R.id.drawerUserName)).setText(welcome);
    }

    private void bindStats() {
        AppDatabase db = AppDatabase.getInstance(this);
        if (session.isAdmin()) {
            observeCount(db.userDao().observeFacultyCount(), R.id.countFaculty);
            observeCount(db.courseDao().observeCount(), R.id.countCourses);
            observeCount(db.classroomDao().observeCount(), R.id.countClassrooms);
            observeCount(db.timetableDao().observeCount(), R.id.countClasses);

            findViewById(R.id.cardFaculty).setOnClickListener(v -> openManageFaculty());
            findViewById(R.id.cardCourses).setOnClickListener(v -> openManageCourses());
            findViewById(R.id.cardClassrooms).setOnClickListener(v -> openManageClassrooms());
            findViewById(R.id.cardClasses).setOnClickListener(v -> openTimetable());
            findViewById(R.id.layoutAdminModules).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.cardFaculty).setVisibility(View.GONE);
            findViewById(R.id.cardCourses).setVisibility(View.GONE);
            findViewById(R.id.cardClassrooms).setVisibility(View.GONE);
            findViewById(R.id.layoutAdminModules).setVisibility(View.GONE);
            ((TextView) findViewById(R.id.labelClasses)).setText(R.string.stat_my_classes);
            observeCount(db.timetableDao().observeCountForFaculty(session.getUserId()), R.id.countClasses);
            findViewById(R.id.cardClasses).setOnClickListener(v -> openTimetable());

            // Hide Admin group in navigation drawer for faculty users
            navigationView.getMenu().setGroupVisible(R.id.group_admin, false);
        }
    }

    private void observeCount(LiveData<Integer> source, int textViewId) {
        TextView view = findViewById(textViewId);
        source.observe(this, value -> view.setText(String.valueOf(value == null ? 0 : value)));
    }

    private void bindButtons() {
        findViewById(R.id.buttonTimetable).setOnClickListener(v -> openTimetable());
        findViewById(R.id.buttonChangeRequests).setOnClickListener(v -> openChangeRequests());
        findViewById(R.id.buttonAssistant).setOnClickListener(v -> openAssistant());
        findViewById(R.id.buttonAutoGenerator).setOnClickListener(v -> openAutoGenerator());
        findViewById(R.id.buttonManageFaculty).setOnClickListener(v -> openManageFaculty());
        findViewById(R.id.buttonManageApprovals).setOnClickListener(v -> openManageApprovals());
        findViewById(R.id.buttonManageCourses).setOnClickListener(v -> openManageCourses());
        findViewById(R.id.buttonManageClassrooms).setOnClickListener(v -> openManageClassrooms());
        findViewById(R.id.buttonLogout).setOnClickListener(v -> confirmLogout());
        findViewById(R.id.buttonSyncNow).setOnClickListener(v -> triggerSync());
    }

    private void triggerSync() {
        textSyncStatus.setText("Status: Syncing local Room storage...");
        syncManager.syncNow(result -> {
            if (result.success) {
                textSyncStatus.setText("Status: Central backend synced (" + result.pushedCount + " pushed)");
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show();
            } else {
                textSyncStatus.setText("Status: " + result.message);
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bindNavigation() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            drawerLayout.closeDrawers();
            if (id == R.id.nav_timetable) {
                openTimetable();
            } else if (id == R.id.nav_change_requests) {
                openChangeRequests();
            } else if (id == R.id.nav_assistant) {
                openAssistant();
            } else if (id == R.id.nav_notifications) {
                openNotifications();
            } else if (id == R.id.nav_manage_faculty) {
                openManageFaculty();
            } else if (id == R.id.nav_manage_courses) {
                openManageCourses();
            } else if (id == R.id.nav_manage_classrooms) {
                openManageClassrooms();
            } else if (id == R.id.nav_auto_generator) {
                openAutoGenerator();
            } else if (id == R.id.nav_profile) {
                showProfile();
            } else if (id == R.id.nav_theme) {
                showThemeDialog();
            } else if (id == R.id.nav_logout) {
                confirmLogout();
            }
            return true;
        });
    }

    private void showThemeDialog() {
        String[] options = {"Light Mode", "Dark Mode", "System Default"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Select App Theme")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
                    } else if (which == 1) {
                        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
                    } else {
                        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                    }
                })
                .show();
    }

    private void openTimetable() {
        startActivity(new Intent(this, TimetableActivity.class));
    }

    private void openChangeRequests() {
        startActivity(new Intent(this, ChangeRequestsActivity.class));
    }

    private void openAssistant() {
        startActivity(new Intent(this, AssistantActivity.class));
    }

    private void openNotifications() {
        startActivity(new Intent(this, NotificationsActivity.class));
    }

    private void openAutoGenerator() {
        startActivity(new Intent(this, AutoGeneratorActivity.class));
    }

    private void openManageFaculty() {
        startActivity(new Intent(this, ManageFacultyActivity.class));
    }

    private void openManageApprovals() {
        startActivity(new Intent(this, com.cusit.ssosmartschedule.ui.admin.ManageFacultyApprovalsActivity.class));
    }

    private void openManageCourses() {
        startActivity(new Intent(this, ManageCoursesActivity.class));
    }

    private void openManageClassrooms() {
        startActivity(new Intent(this, ManageClassroomsActivity.class));
    }

    private void showProfile() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_title)
                .setMessage(getString(R.string.profile_body_format,
                        session.getFullName(), session.getEmail(), getString(roleLabel())))
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }

    private int roleLabel() {
        return session.isAdmin() ? R.string.role_admin : R.string.role_faculty;
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_message)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.action_logout, (d, w) -> {
                    session.clear();
                    goToLogin();
                })
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
