package com.unlearnarc.generativeui.repository;

import com.unlearnarc.generativeui.model.UiGenerationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UiGenerationHistoryRepository extends JpaRepository<UiGenerationHistory, String> {}
