package com.unlearnarc.user.repository;

import com.unlearnarc.user.entity.LearningDay;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LearningDayRepository extends JpaRepository<LearningDay, String> {
    Optional<LearningDay> findByUserIdAndLearningDate(String userId, LocalDate date);
    List<LearningDay> findByUserIdAndLearningDateBetweenOrderByLearningDateAsc(String userId, LocalDate from, LocalDate to);
}
