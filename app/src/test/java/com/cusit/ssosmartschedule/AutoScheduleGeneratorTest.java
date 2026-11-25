package com.cusit.ssosmartschedule;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.User;
import com.cusit.ssosmartschedule.domain.AutoScheduleGenerator;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AutoScheduleGeneratorTest {

    @Test
    public void testAutoScheduleGeneration() {
        List<Course> courses = new ArrayList<>();
        Course c1 = new Course();
        c1.id = 1;
        c1.code = "CS-101";
        c1.title = "Programming";
        courses.add(c1);

        List<User> faculty = new ArrayList<>();
        User f1 = new User();
        f1.id = 10;
        f1.fullName = "Dr. Ali";
        faculty.add(f1);

        List<Classroom> rooms = new ArrayList<>();
        Classroom r1 = new Classroom();
        r1.id = 100;
        r1.name = "Room 1";
        rooms.add(r1);

        List<String> sections = Collections.singletonList("BSSE-1A");

        AutoScheduleGenerator.GenerationResult result = AutoScheduleGenerator.generate(
                courses, faculty, rooms, sections, new ArrayList<>(), true);

        assertEquals(1, result.generatedCount);
        assertEquals(0, result.unassignedCount);
        assertEquals(1, result.generatedEntries.size());
        assertEquals("BSSE-1A", result.generatedEntries.get(0).section);
    }
}
