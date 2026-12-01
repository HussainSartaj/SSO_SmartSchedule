package com.cusit.ssosmartschedule;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.cusit.ssosmartschedule.data.entity.Classroom;
import com.cusit.ssosmartschedule.data.entity.Course;
import com.cusit.ssosmartschedule.data.entity.User;
import com.cusit.ssosmartschedule.domain.OfflineAssistantEngine;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class OfflineAssistantEngineTest {

    @Test
    public void testAssistantQueryProcessing() {
        User user = new User();
        user.fullName = "Test User";
        user.role = User.ROLE_FACULTY;

        List<Course> courses = new ArrayList<>();
        Course c1 = new Course();
        c1.code = "CS-301";
        c1.title = "Software Engineering";
        c1.creditHours = 3;
        courses.add(c1);

        List<Classroom> rooms = new ArrayList<>();
        Classroom r1 = new Classroom();
        r1.name = "Room 101";
        r1.capacity = 40;
        rooms.add(r1);

        List<User> faculty = new ArrayList<>();
        faculty.add(user);

        OfflineAssistantEngine.AssistantResponse resp = OfflineAssistantEngine.processQuery(
                "CS-301", user, new ArrayList<>(), courses, rooms, faculty, new OfflineAssistantEngine.AssistantContext());

        assertNotNull(resp);
        assertNotNull(resp.reply);
        assertTrue(resp.reply.contains("CS-301"));
    }
}
