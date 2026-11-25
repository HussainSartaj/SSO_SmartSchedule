package com.cusit.ssosmartschedule.data;

import com.cusit.ssosmartschedule.core.PasswordHasher;
import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.TimetableEntry;
import com.cusit.ssosmartschedule.data.entity.User;

/** Inserts demonstration data on first launch. Must run on the DB thread. */
public final class DatabaseSeeder {

    private DatabaseSeeder() { }

    public static void seedIfEmpty(AppDatabase db) {
        if (db.userDao().count() > 0) {
            return;
        }
        db.runInTransaction(() -> {
            db.userDao().insert(user("Administrator", "admin@cusit.edu.pk", "admin123", User.ROLE_ADMIN));
            long f1 = db.userDao().insert(user("Faculty Member", "faculty@cusit.edu.pk", "faculty123", User.ROLE_FACULTY));
            long f2 = db.userDao().insert(user("Dr. Imran Ali", "imran.ali@cusit.edu.pk", "faculty123", User.ROLE_FACULTY));
            long f3 = db.userDao().insert(user("Ms. Sana Gul", "sana.gul@cusit.edu.pk", "faculty123", User.ROLE_FACULTY));

            long se = db.courseDao().insert(course("CS-301", "Software Engineering", 3));
            long coal = db.courseDao().insert(course("CS-221", "Computer Organization & Assembly Language", 3));
            long stats = db.courseDao().insert(course("MT-205", "Statistics", 3));
            long econ = db.courseDao().insert(course("EC-101", "Economics", 3));
            db.courseDao().insert(course("HU-110", "Civics", 2));

            long r101 = db.classroomDao().insert(room("Room 101", 40));
            long r102 = db.classroomDao().insert(room("Room 102", 40));
            long lab1 = db.classroomDao().insert(room("Lab 1", 30));
            db.classroomDao().insert(room("Seminar Hall", 80));

            db.timetableDao().insert(entry(se, f1, r101, 1, 9 * 60, 10 * 60 + 30, "BSSE-5A"));
            db.timetableDao().insert(entry(coal, f2, lab1, 1, 11 * 60, 12 * 60 + 30, "BSSE-3A"));
            db.timetableDao().insert(entry(stats, f3, r102, 2, 9 * 60, 10 * 60 + 30, "BSSE-3B"));
            db.timetableDao().insert(entry(econ, f1, r101, 3, 10 * 60, 11 * 60 + 30, "BSSE-1A"));
        });
    }

    private static User user(String name, String email, String password, String role) {
        User u = new User();
        u.fullName = name;
        u.email = email;
        u.salt = PasswordHasher.generateSalt();
        u.passwordHash = PasswordHasher.hash(password, u.salt);
        u.role = role;
        return u;
    }

    private static Course course(String code, String title, int credits) {
        Course c = new Course();
        c.code = code;
        c.title = title;
        c.creditHours = credits;
        return c;
    }

    private static Classroom room(String name, int capacity) {
        Classroom r = new Classroom();
        r.name = name;
        r.capacity = capacity;
        return r;
    }

    private static TimetableEntry entry(long course, long faculty, long room, int day, int start, int end, String section) {
        TimetableEntry e = new TimetableEntry();
        e.courseId = course;
        e.facultyId = faculty;
        e.classroomId = room;
        e.dayOfWeek = day;
        e.startMinute = start;
        e.endMinute = end;
        e.section = section;
        return e;
    }
}
