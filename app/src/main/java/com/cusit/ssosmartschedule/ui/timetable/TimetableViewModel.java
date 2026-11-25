package com.cusit.ssosmartschedule.ui.timetable;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.cusit.ssosmartschedule.core.SessionManager;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.dao.TimetableDao;
import com.cusit.ssosmartschedule.data.model.TimetableItem;

import java.util.List;

public class TimetableViewModel extends AndroidViewModel {

    private final LiveData<List<TimetableItem>> items;

    public TimetableViewModel(@NonNull Application application) {
        super(application);
        SessionManager session = new SessionManager(application);
        TimetableDao dao = AppDatabase.getInstance(application).timetableDao();
        // Admins see everything; faculty only see their own classes.
        items = session.isAdmin() ? dao.observeAll() : dao.observeForFaculty(session.getUserId());
    }

    public LiveData<List<TimetableItem>> getItems() {
        return items;
    }
}
