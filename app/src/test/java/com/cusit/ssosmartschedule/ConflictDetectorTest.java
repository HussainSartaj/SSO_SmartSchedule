package com.cusit.ssosmartschedule;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.cusit.ssosmartschedule.data.entity.TimetableEntry;
import com.cusit.ssosmartschedule.domain.ConflictDetector;
import com.cusit.ssosmartschedule.domain.ConflictDetector.ConflictType;

import org.junit.Test;

import java.util.Collections;

public class ConflictDetectorTest {

    private static TimetableEntry entry(long faculty, long room, int day, int start, int end) {
        TimetableEntry e = new TimetableEntry();
        e.facultyId = faculty;
        e.classroomId = room;
        e.dayOfWeek = day;
        e.startMinute = start;
        e.endMinute = end;
        return e;
    }

    @Test
    public void overlappingWindowsConflict() {
        assertTrue(ConflictDetector.overlaps(540, 630, 600, 690));
        assertTrue(ConflictDetector.overlaps(540, 630, 540, 630));
    }

    @Test
    public void backToBackClassesDoNotConflict() {
        assertFalse(ConflictDetector.overlaps(540, 630, 630, 720));
    }

    @Test
    public void detectsFacultyClash() {
        TimetableEntry existing = entry(1, 10, 1, 540, 630);
        TimetableEntry candidate = entry(1, 11, 1, 600, 690);
        assertEquals(ConflictType.FACULTY,
                ConflictDetector.detect(Collections.singletonList(existing), candidate));
    }

    @Test
    public void detectsRoomClash() {
        TimetableEntry existing = entry(1, 10, 1, 540, 630);
        TimetableEntry candidate = entry(2, 10, 1, 600, 690);
        assertEquals(ConflictType.CLASSROOM,
                ConflictDetector.detect(Collections.singletonList(existing), candidate));
    }

    @Test
    public void detectsBothClash() {
        TimetableEntry existing = entry(1, 10, 1, 540, 630);
        TimetableEntry candidate = entry(1, 10, 1, 540, 600);
        assertEquals(ConflictType.BOTH,
                ConflictDetector.detect(Collections.singletonList(existing), candidate));
    }

    @Test
    public void differentDayIsNotAConflict() {
        TimetableEntry existing = entry(1, 10, 1, 540, 630);
        TimetableEntry candidate = entry(1, 10, 2, 540, 630);
        assertEquals(ConflictType.NONE,
                ConflictDetector.detect(Collections.singletonList(existing), candidate));
    }
}
