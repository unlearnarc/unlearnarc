package com.unlearnarc.user.service;

import com.unlearnarc.user.entity.*;
import com.unlearnarc.user.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.List;

@Service @RequiredArgsConstructor
@Transactional
public class LearningPreferencesService {
    private final UserRepository users;
    private final LearningDayRepository days;
    private final Clock clock;

    public boolean setFocus(String email, boolean focus) {
        User owner = owner(email);
        User user = users.lockForContestScoring(owner.getId()).orElseThrow();
        if (!Boolean.valueOf(focus).equals(user.getFocusOwnProgress())) user.setLastSeenRank(null);
        user.setFocusOwnProgress(focus);
        users.save(user);
        return focus;
    }

    public Day saveToday(String email, boolean rest, String reflection) {
        User owner = owner(email);
        users.lockForContestScoring(owner.getId()).orElseThrow();
        String text = reflection.strip();
        if (!rest && text.isEmpty()) throw new IllegalArgumentException("Describe something you learned today");
        LocalDate today = LocalDate.now(clock);
        LearningDay day = days.findByUserIdAndLearningDate(owner.getId(), today).orElseGet(LearningDay::new);
        day.setUserId(owner.getId()); day.setLearningDate(today);
        day.setRestDay(rest); day.setReflection(text);
        return view(days.save(day));
    }

    @Transactional(readOnly = true)
    public List<Day> calendar(String email) {
        LocalDate today = LocalDate.now(clock);
        return days.findByUserIdAndLearningDateBetweenOrderByLearningDateAsc(owner(email).getId(), today.minusDays(400), today)
                .stream().map(this::view).toList();
    }
    private User owner(String email) {
        return users.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found"));
    }
    private Day view(LearningDay d) { return new Day(d.getLearningDate(), d.isRestDay(), d.getReflection()); }
    public record Day(LocalDate date, boolean restDay, String reflection) {}
}
