package com.cusit.ssosmartschedule.domain;

import com.cusit.ssosmartschedule.core.TimeFormat;
import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.User;
import com.cusit.ssosmartschedule.data.model.TimetableItem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class OfflineAssistantEngine {

    public static final class AssistantResponse {
        public final String reply;
        public final List<String> suggestions;

        public AssistantResponse(String reply, List<String> suggestions) {
            this.reply = reply;
            this.suggestions = suggestions;
        }
    }

    private OfflineAssistantEngine() {}

    public static AssistantResponse processQuery(
            String query,
            User currentUser,
            List<TimetableItem> allItems,
            List<Course> courses,
            List<Classroom> rooms,
            List<User> faculty) {

        if (query == null || query.trim().isEmpty()) {
            return new AssistantResponse(
                    "Hello! I am your SSO SmartSchedule Offline Assistant. Ask me about your timetable, room availability, or course schedules.",
                    getStandardSuggestions());
        }

        String q = query.toLowerCase(Locale.ROOT).trim();

        // 1. Next class / Today schedule query
        if (q.contains("next class") || q.contains("today") || q.contains("my class")) {
            return handleTodaySchedule(currentUser, allItems);
        }

        // 2. Specific Day query (Monday, Tuesday, etc.)
        for (int day = 1; day <= 6; day++) {
            String dayName = getDayName(day).toLowerCase(Locale.ROOT);
            if (q.contains(dayName)) {
                return handleDaySchedule(day, dayName, currentUser, allItems);
            }
        }

        // 3. Room availability query (e.g. "free room", "available room", "lab 1")
        if (q.contains("free room") || q.contains("available room") || q.contains("classroom") || q.contains("vacant")) {
            return handleRoomAvailability(q, rooms, allItems);
        }

        // 4. Course lookup (e.g. "who teaches cs-301", "cs-301", "software engineering")
        for (Course c : courses) {
            if (q.contains(c.code.toLowerCase(Locale.ROOT)) || q.contains(c.title.toLowerCase(Locale.ROOT))) {
                return handleCourseLookup(c, allItems);
            }
        }

        // 5. Faculty search (e.g. "where is dr imran", "faculty", "imran")
        for (User f : faculty) {
            String fName = f.fullName.toLowerCase(Locale.ROOT);
            String lastName = fName.contains(" ") ? fName.substring(fName.lastIndexOf(" ") + 1) : fName;
            if (q.contains(fName) || q.contains(lastName)) {
                return handleFacultyLookup(f, allItems);
            }
        }

        // 6. Stats & General info
        if (q.contains("how many") || q.contains("total") || q.contains("stats")) {
            return new AssistantResponse(
                    "📊 SmartSchedule Offline Statistics:\n"
                            + "• Total Courses: " + courses.size() + "\n"
                            + "• Total Classrooms: " + rooms.size() + "\n"
                            + "• Total Faculty Members: " + faculty.size() + "\n"
                            + "• Scheduled Classes: " + allItems.size(),
                    getStandardSuggestions());
        }

        // 7. Fallback response
        return new AssistantResponse(
                "I couldn't find a direct match for \"" + query + "\". You can ask questions like:\n"
                        + "• \"What is my schedule today?\"\n"
                        + "• \"Which rooms are free on Monday?\"\n"
                        + "• \"Where is Dr. Imran teaching?\"\n"
                        + "• \"Who teaches CS-301?\"",
                getStandardSuggestions());
    }

    private static AssistantResponse handleTodaySchedule(User currentUser, List<TimetableItem> allItems) {
        Calendar cal = Calendar.getInstance();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK); // 1 = Sun, 2 = Mon ... 7 = Sat
        int currentDay = dayOfWeek == Calendar.SUNDAY ? 1 : dayOfWeek - 1; // Map to 1=Mon..6=Sat

        int nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);

        List<TimetableItem> userItems = filterItems(allItems, currentUser, currentDay);

        if (userItems.isEmpty()) {
            return new AssistantResponse(
                    "You have no scheduled classes for today (" + getDayName(currentDay) + "). Enjoy your free day!",
                    getStandardSuggestions());
        }

        StringBuilder sb = new StringBuilder("📅 Your Schedule for Today (" + getDayName(currentDay) + "):\n\n");
        TimetableItem nextItem = null;

        for (TimetableItem item : userItems) {
            String timeStr = TimeFormat.minutes(item.startMinute) + " - " + TimeFormat.minutes(item.endMinute);
            sb.append("• ").append(timeStr).append("\n  ")
                    .append(item.courseCode).append(" (").append(item.section).append(")\n  ")
                    .append("📍 ").append(item.classroomName).append("\n\n");

            if (nextItem == null && item.startMinute >= nowMinutes) {
                nextItem = item;
            }
        }

        if (nextItem != null) {
            sb.append("⏳ Next upcoming class: ").append(nextItem.courseCode)
                    .append(" in ").append(nextItem.classroomName)
                    .append(" at ").append(TimeFormat.minutes(nextItem.startMinute));
        }

        return new AssistantResponse(sb.toString().trim(), getStandardSuggestions());
    }

    private static AssistantResponse handleDaySchedule(int day, String dayName, User currentUser, List<TimetableItem> allItems) {
        List<TimetableItem> dayItems = filterItems(allItems, currentUser, day);
        if (dayItems.isEmpty()) {
            return new AssistantResponse(
                    "No classes scheduled for " + capitalize(dayName) + ".",
                    getStandardSuggestions());
        }

        StringBuilder sb = new StringBuilder("📅 Schedule for " + capitalize(dayName) + ":\n\n");
        for (TimetableItem item : dayItems) {
            sb.append("• ").append(TimeFormat.minutes(item.startMinute)).append(" - ")
                    .append(TimeFormat.minutes(item.endMinute)).append("\n  ")
                    .append(item.courseCode).append(" · ").append(item.courseTitle).append("\n  ")
                    .append("Faculty: ").append(item.facultyName).append(" | Room: ").append(item.classroomName).append("\n\n");
        }
        return new AssistantResponse(sb.toString().trim(), getStandardSuggestions());
    }

    private static AssistantResponse handleRoomAvailability(String query, List<Classroom> rooms, List<TimetableItem> allItems) {
        int targetDay = 1; // Default Monday if unspecified
        for (int d = 1; d <= 6; d++) {
            if (query.contains(getDayName(d).toLowerCase(Locale.ROOT))) {
                targetDay = d;
                break;
            }
        }

        Set<Long> occupiedRoomIds = new HashSet<>();
        for (TimetableItem item : allItems) {
            if (item.dayOfWeek == targetDay) {
                // Approximate active occupied rooms for target day
                for (Classroom r : rooms) {
                    if (r.name.equalsIgnoreCase(item.classroomName)) {
                        occupiedRoomIds.add(r.id);
                    }
                }
            }
        }

        StringBuilder sb = new StringBuilder("🏫 Room Availability for " + getDayName(targetDay) + ":\n\n");
        int count = 0;
        for (Classroom room : rooms) {
            if (!occupiedRoomIds.contains(room.id)) {
                sb.append("✅ ").append(room.name).append(" (Capacity: ").append(room.capacity).append(")\n");
                count++;
            }
        }

        if (count == 0) {
            sb.append("All classrooms have classes assigned on ").append(getDayName(targetDay)).append(".");
        } else {
            sb.append("\n💡 Total ").append(count).append(" classrooms currently fully or partially free.");
        }

        return new AssistantResponse(sb.toString().trim(), getStandardSuggestions());
    }

    private static AssistantResponse handleCourseLookup(Course course, List<TimetableItem> allItems) {
        StringBuilder sb = new StringBuilder("📖 Course Details: " + course.code + " - " + course.title + "\n");
        sb.append("Credit Hours: ").append(course.creditHours).append("\n\n");
        sb.append("Scheduled Sessions:\n");

        int count = 0;
        for (TimetableItem item : allItems) {
            if (item.courseCode.equalsIgnoreCase(course.code)) {
                sb.append("• ").append(getDayName(item.dayOfWeek)).append(" ")
                        .append(TimeFormat.minutes(item.startMinute)).append("-").append(TimeFormat.minutes(item.endMinute))
                        .append(" | ").append(item.section).append(" | ").append(item.classroomName)
                        .append(" (Taught by ").append(item.facultyName).append(")\n");
                count++;
            }
        }

        if (count == 0) {
            sb.append("No active sessions currently scheduled for this course.");
        }

        return new AssistantResponse(sb.toString().trim(), getStandardSuggestions());
    }

    private static AssistantResponse handleFacultyLookup(User faculty, List<TimetableItem> allItems) {
        StringBuilder sb = new StringBuilder("👨‍🏫 Schedule for " + faculty.fullName + ":\n\n");
        int count = 0;
        for (TimetableItem item : allItems) {
            if (item.facultyName.equalsIgnoreCase(faculty.fullName)) {
                sb.append("• ").append(getDayName(item.dayOfWeek)).append(" ")
                        .append(TimeFormat.minutes(item.startMinute)).append("-").append(TimeFormat.minutes(item.endMinute))
                        .append(" | ").append(item.courseCode).append(" (").append(item.section).append(")")
                        .append(" in ").append(item.classroomName).append("\n");
                count++;
            }
        }

        if (count == 0) {
            sb.append("No classes currently scheduled for ").append(faculty.fullName).append(".");
        }

        return new AssistantResponse(sb.toString().trim(), getStandardSuggestions());
    }

    private static List<TimetableItem> filterItems(List<TimetableItem> items, User user, int day) {
        List<TimetableItem> result = new ArrayList<>();
        boolean isAdmin = user != null && User.ROLE_ADMIN.equals(user.role);
        for (TimetableItem item : items) {
            if (item.dayOfWeek == day) {
                if (isAdmin || (user != null && item.facultyName.equalsIgnoreCase(user.fullName))) {
                    result.add(item);
                }
            }
        }
        return result;
    }

    private static List<String> getStandardSuggestions() {
        List<String> list = new ArrayList<>();
        list.add("What is my schedule today?");
        list.add("Available rooms on Monday");
        list.add("Who teaches CS-301?");
        list.add("Where is Dr. Imran teaching?");
        return list;
    }

    private static String getDayName(int day) {
        switch (day) {
            case 1: return "Monday";
            case 2: return "Tuesday";
            case 3: return "Wednesday";
            case 4: return "Thursday";
            case 5: return "Friday";
            case 6: return "Saturday";
            default: return "Sunday";
        }
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase(Locale.ROOT) + str.substring(1);
    }
}
