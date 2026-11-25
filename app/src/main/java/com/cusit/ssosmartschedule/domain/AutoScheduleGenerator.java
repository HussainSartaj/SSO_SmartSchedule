package com.cusit.ssosmartschedule.domain;

import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.TimetableEntry;
import com.cusit.ssosmartschedule.data.entity.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AutoScheduleGenerator {

    public static final class Slot {
        public final int startMinute;
        public final int endMinute;

        public Slot(int startMinute, int endMinute) {
            this.startMinute = startMinute;
            this.endMinute = endMinute;
        }
    }

    public static final class GenerationResult {
        public final List<TimetableEntry> generatedEntries;
        public final int generatedCount;
        public final int unassignedCount;
        public final String summaryLog;

        public GenerationResult(List<TimetableEntry> generatedEntries, int generatedCount, int unassignedCount, String summaryLog) {
            this.generatedEntries = generatedEntries;
            this.generatedCount = generatedCount;
            this.unassignedCount = unassignedCount;
            this.summaryLog = summaryLog;
        }
    }

    private AutoScheduleGenerator() {}

    public static GenerationResult generate(
            List<Course> courses,
            List<User> faculty,
            List<Classroom> classrooms,
            List<String> sections,
            List<TimetableEntry> existingEntries,
            boolean clearExisting) {

        if (courses.isEmpty() || faculty.isEmpty() || classrooms.isEmpty() || sections.isEmpty()) {
            return new GenerationResult(new ArrayList<>(), 0, 0, "Insufficient resources (courses, faculty, classrooms, or sections are missing).");
        }

        List<TimetableEntry> activeEntries = clearExisting ? new ArrayList<>() : new ArrayList<>(existingEntries);
        List<TimetableEntry> newEntries = new ArrayList<>();

        List<Slot> slots = new ArrayList<>();
        slots.add(new Slot(8 * 60 + 30, 10 * 60));      // 08:30 - 10:00
        slots.add(new Slot(10 * 60, 11 * 60 + 30));     // 10:00 - 11:30
        slots.add(new Slot(11 * 60 + 30, 13 * 60));     // 11:30 - 13:00
        slots.add(new Slot(13 * 60 + 30, 15 * 60));     // 13:30 - 15:00
        slots.add(new Slot(15 * 60, 16 * 60 + 30));     // 15:00 - 16:30

        int generatedCount = 0;
        int unassignedCount = 0;
        StringBuilder log = new StringBuilder();

        int facultyIndex = 0;

        for (String section : sections) {
            for (Course course : courses) {
                User assignedFaculty = faculty.get(facultyIndex % faculty.size());
                facultyIndex++;

                boolean assigned = false;

                // Try days 1 to 5 (Mon to Fri)
                List<Integer> days = new ArrayList<>();
                for (int d = 1; d <= 5; d++) days.add(d);
                Collections.shuffle(days);

                for (int day : days) {
                    if (assigned) break;

                    for (Slot slot : slots) {
                        if (assigned) break;

                        for (Classroom room : classrooms) {
                            if (isConflict(activeEntries, day, assignedFaculty.id, room.id, section, slot.startMinute, slot.endMinute)) {
                                continue;
                            }

                            TimetableEntry entry = new TimetableEntry();
                            entry.courseId = course.id;
                            entry.facultyId = assignedFaculty.id;
                            entry.classroomId = room.id;
                            entry.dayOfWeek = day;
                            entry.startMinute = slot.startMinute;
                            entry.endMinute = slot.endMinute;
                            entry.section = section;

                            activeEntries.add(entry);
                            newEntries.add(entry);
                            generatedCount++;
                            assigned = true;
                            break;
                        }
                    }
                }

                if (!assigned) {
                    unassignedCount++;
                    log.append("• Could not schedule ").append(course.code).append(" for ").append(section).append("\n");
                }
            }
        }

        log.insert(0, "Automated Generation Complete:\n"
                + "• Successfully Scheduled: " + generatedCount + " classes\n"
                + "• Unassigned Due to Constraints: " + unassignedCount + "\n\n");

        return new GenerationResult(newEntries, generatedCount, unassignedCount, log.toString());
    }

    private static boolean isConflict(
            List<TimetableEntry> entries,
            int day,
            long facultyId,
            long roomId,
            String section,
            int startMinute,
            int endMinute) {

        for (TimetableEntry existing : entries) {
            if (existing.dayOfWeek != day) continue;

            if (ConflictDetector.overlaps(existing.startMinute, existing.endMinute, startMinute, endMinute)) {
                if (existing.facultyId == facultyId) return true;
                if (existing.classroomId == roomId) return true;
                if (existing.section.equalsIgnoreCase(section)) return true;
            }
        }
        return false;
    }
}
