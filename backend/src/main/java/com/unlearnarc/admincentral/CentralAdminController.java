package com.unlearnarc.admincentral;

import com.unlearnarc.common.ApiResponse;
import com.unlearnarc.contest.repository.ContestRepository;
import com.unlearnarc.course.repository.CourseRepository;
import com.unlearnarc.note.repository.NoteRepository;
import com.unlearnarc.quspool.repository.QuestionRepository;
import com.unlearnarc.security.iam.ActiveUserGuard;
import com.unlearnarc.topic.repository.TopicRepository;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** What the Combine central admin needs from UnlearnArc: headline numbers and learner management. */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/central")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class CentralAdminController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;
    private final ContestRepository contestRepository;
    private final NoteRepository noteRepository;
    private final ActiveUserGuard activeUserGuard;

    public record Summary(long learners, long activeLearners, long courses, long topics, long questions, long contests, long notes) {}

    public record LearnerRow(String id, String name, String email, String region, Long points, Long rank,
                             Integer currentStreak, Integer longestStreak, LocalDate lastActivityDate,
                             String authProvider, boolean active, LocalDateTime createdAt) {
        static LearnerRow of(User u) {
            return new LearnerRow(u.getId(), u.getName() == null ? "" : u.getName().trim(), u.getEmail() == null ? "" : u.getEmail().trim(),
                    u.getRegion() == null ? null : u.getRegion().trim(), u.getPoints(), u.getRank(), u.getCurrentStreak(), u.getLongestStreak(),
                    u.getLastActivityDate(), u.getAuthProvider() == null ? null : u.getAuthProvider().name(),
                    !Boolean.FALSE.equals(u.getIsActive()), u.getCreatedAt());
        }
    }

    public record LearnerPage(long total, List<LearnerRow> learners) {}

    public record ActiveRequest(@NotNull Boolean active) {}

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Summary>> summary() {
        return ResponseEntity.ok(ApiResponse.ok(new Summary(
                userRepository.count(), userRepository.countByIsActiveTrue(), courseRepository.count(), topicRepository.count(),
                questionRepository.count(), contestRepository.count(), noteRepository.count()), "Summary"));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<LearnerPage>> users(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        Page<User> found = userRepository.searchForAdmin(q.trim().length() > 60 ? q.trim().substring(0, 60) : q.trim(),
                PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size))));
        return ResponseEntity.ok(ApiResponse.ok(new LearnerPage(found.getTotalElements(),
                found.getContent().stream().map(LearnerRow::of).toList()), "Learners"));
    }

    @PatchMapping("/users/{id}/active")
    public ResponseEntity<ApiResponse<LearnerRow>> setActive(@PathVariable String id, @Valid @RequestBody ActiveRequest request) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return ResponseEntity.status(404).body(ApiResponse.error("Learner not found"));
        user.setIsActive(request.active());
        userRepository.save(user);
        activeUserGuard.forget(user.getEmail());
        log.info("[ADMIN] Learner {}", request.active() ? "enabled" : "disabled");
        return ResponseEntity.ok(ApiResponse.ok(LearnerRow.of(user), request.active() ? "Learner enabled" : "Learner disabled"));
    }
}
