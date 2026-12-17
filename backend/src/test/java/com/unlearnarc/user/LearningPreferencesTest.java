package com.unlearnarc.user;

import com.unlearnarc.user.entity.*;
import com.unlearnarc.user.repository.*;
import com.unlearnarc.user.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.*;
import org.springframework.test.context.ActiveProfiles;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest @ActiveProfiles("test")
@Import({LearningPreferencesService.class, LeaderboardService.class, LearningPreferencesTest.TimeConfig.class})
class LearningPreferencesTest {
    @org.springframework.boot.test.context.TestConfiguration static class TimeConfig {
        @Bean Clock clock() { return Clock.fixed(Instant.parse("2026-01-10T12:00:00Z"), ZoneOffset.UTC); }
    }
    @Autowired UserRepository users;
    @Autowired LearningDayRepository days;
    @Autowired LearningPreferencesService service;
    @Autowired LeaderboardService leaderboard;
    private User student(String email) { return users.saveAndFlush(User.builder().name("Learner").email(email).points(100L).build()); }

    @Test void defaultsPrivateAndExplicitOptInRestoresAlertsWithoutStaleCelebrations() {
        User u = student("focus@example.test");
        assertTrue(u.getFocusOwnProgress());
        u.setLastSeenRank(5); users.saveAndFlush(u);
        assertFalse(leaderboard.checkRankChange(u.getId()).changed());
        assertEquals(5, users.findById(u.getId()).orElseThrow().getLastSeenRank());
        service.setFocus(u.getEmail(), false);
        assertNull(users.findById(u.getId()).orElseThrow().getLastSeenRank());
        assertFalse(leaderboard.checkRankChange(u.getId()).changed());
        assertEquals(100L, users.findById(u.getId()).orElseThrow().getPoints());
    }
    @Test void reflectionsArePrivateIdempotentAndRestDoesNotMutateLegacyCounters() {
        User u = student("journal@example.test");
        u.setCurrentStreak(7); u.setLongestStreak(10); users.saveAndFlush(u);
        service.saveToday(u.getEmail(), false, "  Learned binary search  ");
        service.saveToday(u.getEmail(), false, "Learned teamwork");
        assertEquals(1, days.count());
        assertEquals("Learned teamwork", service.calendar(u.getEmail()).getFirst().reflection());
        service.saveToday(u.getEmail(), true, "Resting");
        assertTrue(service.calendar(u.getEmail()).getFirst().restDay());
        assertEquals(7, users.findById(u.getId()).orElseThrow().getCurrentStreak());
        assertEquals(10, users.findById(u.getId()).orElseThrow().getLongestStreak());
        assertTrue(service.calendar(student("other@example.test").getEmail()).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> service.saveToday(u.getEmail(), false, "  "));
    }
}
