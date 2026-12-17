package com.unlearnarc.generativeui.dto;

import java.util.List;

public record StudentContext(
        String studentId,
        String skillLevel,
        Integer currentStreak,
        List<String> enrolledCourses,
        List<String> weakTopics,
        List<String> completedTopics
) {}
