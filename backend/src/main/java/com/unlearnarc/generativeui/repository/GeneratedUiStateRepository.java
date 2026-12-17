package com.unlearnarc.generativeui.repository;

import com.unlearnarc.generativeui.model.GeneratedUiState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GeneratedUiStateRepository extends JpaRepository<GeneratedUiState, String> {
    Optional<GeneratedUiState> findByUiIdAndStudentId(String uiId, String studentId);
    void deleteByUiId(String uiId);
}
