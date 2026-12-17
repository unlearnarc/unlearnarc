package com.unlearnarc.generativeui.repository;

import com.unlearnarc.generativeui.model.GeneratedUi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GeneratedUiRepository extends JpaRepository<GeneratedUi, String> {
    List<GeneratedUi> findByStudentIdOrderByUpdatedAtDesc(String studentId);
    Optional<GeneratedUi> findByIdAndStudentId(String id, String studentId);
}
