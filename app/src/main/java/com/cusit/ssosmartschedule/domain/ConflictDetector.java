package com.cusit.ssosmartschedule.domain;

import com.cusit.ssosmartschedule.data.entity.TimetableEntry;

import java.util.List;

/** Pure scheduling rules, independent of Android so they can be unit-tested. */
public final class ConflictDetector {

    public enum ConflictType { NONE, FACULTY, CLASSROOM, BOTH }

    private ConflictDetector() { }

    /** Two half-open intervals [s1,e1) and [s2,e2) overlap. Back-to-back classes do not. */
    public static boolean overlaps(int s1, int e1, int s2, int e2) {
        return s1 < e2 && s2 < e1;
    }

    public static ConflictType detect(List<TimetableEntry> existing, TimetableEntry candidate) {
        boolean faculty = false;
        boolean room = false;
        for (TimetableEntry other : existing) {
            if (other.id == candidate.id && candidate.id != 0) {
                continue;
            }
            if (other.dayOfWeek != candidate.dayOfWeek
                    || !overlaps(other.startMinute, other.endMinute, candidate.startMinute, candidate.endMinute)) {
                continue;
            }
            if (other.facultyId == candidate.facultyId) {
                faculty = true;
            }
            if (other.classroomId == candidate.classroomId) {
                room = true;
            }
        }
        if (faculty && room) return ConflictType.BOTH;
        if (faculty) return ConflictType.FACULTY;
        if (room) return ConflictType.CLASSROOM;
        return ConflictType.NONE;
    }
}
