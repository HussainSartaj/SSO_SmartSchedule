package com.cusit.ssosmartschedule.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.cusit.ssosmartschedule.data.dao.ChangeRequestDao;
import com.cusit.ssosmartschedule.data.dao.ClassroomDao;
import com.cusit.ssosmartschedule.data.dao.CourseDao;
import com.cusit.ssosmartschedule.data.dao.NotificationDao;
import com.cusit.ssosmartschedule.data.dao.SyncDao;
import com.cusit.ssosmartschedule.data.dao.TimetableDao;
import com.cusit.ssosmartschedule.data.dao.UserDao;
import com.cusit.ssosmartschedule.data.entity.ChangeRequest;
import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.NotificationEntry;
import com.cusit.ssosmartschedule.data.entity.SyncLog;
import com.cusit.ssosmartschedule.data.entity.TimetableEntry;
import com.cusit.ssosmartschedule.data.entity.User;

@Database(
        entities = {
                User.class,
                Course.class,
                Classroom.class,
                TimetableEntry.class,
                ChangeRequest.class,
                NotificationEntry.class,
                SyncLog.class
        },
        version = 3,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();
    public abstract CourseDao courseDao();
    public abstract ClassroomDao classroomDao();
    public abstract TimetableDao timetableDao();
    public abstract ChangeRequestDao changeRequestDao();
    public abstract NotificationDao notificationDao();
    public abstract SyncDao syncDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(), AppDatabase.class, "smartschedule.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
