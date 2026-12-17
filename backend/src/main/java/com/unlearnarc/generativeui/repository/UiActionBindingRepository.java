package com.unlearnarc.generativeui.repository;

import com.unlearnarc.generativeui.model.UiActionBinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UiActionBindingRepository extends JpaRepository<UiActionBinding, String> {
    Optional<UiActionBinding> findByUiIdAndActionId(String uiId, String actionId);
    void deleteByUiId(String uiId);
}
