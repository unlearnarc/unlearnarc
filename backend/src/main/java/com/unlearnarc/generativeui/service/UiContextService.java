package com.unlearnarc.generativeui.service;

import com.unlearnarc.course.repository.CourseRepository;
import com.unlearnarc.enrollment.repository.EnrolledCourseRepository;
import com.unlearnarc.generativeui.dto.StudentContext;
import com.unlearnarc.quspool.entity.TestResult;
import com.unlearnarc.quspool.repository.TestResultRepository;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UiContextService {

    private final UserRepository users;
    private final EnrolledCourseRepository enrollments;
    private final CourseRepository courses;
    private final TestResultRepository testResults;

    public StudentContext getContext(String studentId) {
        User user = users.findById(studentId).orElse(null);
        int streak = user != null && user.getCurrentStreak() != null ? user.getCurrentStreak() : 0;

        List<String> enrolledCourseNames = new ArrayList<>();
        enrollments.findByUserIdOrderByEnrolledAtDesc(studentId).stream()
                .limit(6)
                .forEach(e -> courses.findById(e.getCourseId())
                        .ifPresent(c -> enrolledCourseNames.add(c.getName())));

        Set<String> weak = new LinkedHashSet<>();
        Set<String> completed = new LinkedHashSet<>();
        for (TestResult r : testResults.findForLearner(studentId)) {
            if (r.getTotalPoints() == null || r.getTotalPoints() <= 0 || r.getEarnedPoints() == null) continue;
            double pct = r.getEarnedPoints() * 100.0 / r.getTotalPoints();
            String label = r.getPoolName() != null ? r.getPoolName() : r.getEntityId();
            if (pct > 60.0) {
                if (completed.size() < 8) completed.add(label);
            } else {
                if (weak.size() < 8) weak.add(label);
            }
        }

        String level = completed.size() >= 5 ? "INTERMEDIATE" : "BEGINNER";
        return new StudentContext(
                studentId,
                level,
                streak,
                enrolledCourseNames,
                List.copyOf(weak),
                List.copyOf(completed)
        );
    }
}
