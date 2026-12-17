package com.unlearnarc.enrollment.controller;

import com.unlearnarc.common.ApiResponse;
import com.unlearnarc.enrollment.dto.CourseProgressResponse;
import com.unlearnarc.enrollment.dto.EnrolledCourseResponse;
import com.unlearnarc.enrollment.service.EnrollmentService;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * STUDENT-facing "my learnings" API.
 *
 * The authenticated user is resolved from the JWT: for USER tokens the filter
 * sets the principal name to the email, so we look up the user id by email
 * (same pattern as ContestController).
 */
@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ADMIN')")
public class EnrollmentController {

    private final EnrollmentService service;
    private final UserRepository userRepo;
    private final com.unlearnarc.enrollment.service.LearningProgressService progressService;

    public record CompletionRequest(boolean completed) {}

    @PutMapping("/topics/{topicId}/completion")
    public ResponseEntity<ApiResponse<Map<String, Object>>> setTopicCompletion(
            @PathVariable String topicId,
            @RequestBody CompletionRequest req,
            Authentication auth) {
        progressService.setTopicCompleted(currentUserId(auth), topicId, req.completed());
        return ResponseEntity.ok(ApiResponse.ok(
                Map.of("topicId", topicId, "completed", req.completed()),
                req.completed() ? "Topic marked as completed" : "Topic completion removed"));
    }

    @PutMapping("/course/{courseId}/completion")
    public ResponseEntity<ApiResponse<CourseProgressResponse>> setCourseCompletion(
            @PathVariable String courseId,
            @RequestBody CompletionRequest req,
            Authentication auth) {
        String userId = currentUserId(auth);
        progressService.setCourseTopicsCompleted(userId, courseId, req.completed());
        return ResponseEntity.ok(ApiResponse.ok(
                progressService.forCourse(userId, courseId),
                req.completed() ? "Course marked as completed" : "Course completion updated"));
    }

    @GetMapping("/course/{courseId}/progress")
    public ResponseEntity<ApiResponse<com.unlearnarc.enrollment.dto.CourseProgressResponse>> progress(
            @PathVariable String courseId, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                progressService.forCourse(currentUserId(auth), courseId), "Learning progress fetched"));
    }

    private final com.unlearnarc.enrollment.service.CourseMindMapService mindMapService;

    /** Enrollment and learner identity are checked inside the single bulk query. */
    @GetMapping("/course/{courseId}/mind-map")
    public ResponseEntity<ApiResponse<com.unlearnarc.enrollment.dto.CourseMindMapResponse>> mindMap(
            @PathVariable String courseId, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                mindMapService.generate(auth.getName(), courseId), "Course mind map fetched"));
    }

    /** Start learning a course — maps it to the current user. Idempotent. */
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<EnrolledCourseResponse>> enroll(
            @PathVariable String courseId, Authentication auth) {
        EnrolledCourseResponse res = service.enroll(currentUserId(auth), courseId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(res, "Course added to your learnings"));
    }

    /** Stop learning a course. */
    @DeleteMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<Void>> unenroll(
            @PathVariable String courseId, Authentication auth) {
        service.unenroll(currentUserId(auth), courseId);
        return ResponseEntity.ok(ApiResponse.deleted());
    }

    /** All courses the current user has started. */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<EnrolledCourseResponse>>> findMine(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                service.findMine(currentUserId(auth)), "My learnings fetched"));
    }

    /** Whether the current user has started a specific course. */
    @GetMapping("/course/{courseId}/status")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> status(
            @PathVariable String courseId, Authentication auth) {
        boolean enrolled = service.isEnrolled(currentUserId(auth), courseId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("enrolled", enrolled), "Enrollment status fetched"));
    }

    private String currentUserId(Authentication auth) {
        if (auth == null) {
            throw new EntityNotFoundException("Unauthenticated");
        }
        String email = auth.getName();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + email));
        return user.getId();
    }
}
