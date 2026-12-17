package com.unlearnarc.generativeui.repository;

import com.unlearnarc.generativeui.model.GeneratedUiVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GeneratedUiVersionRepository extends JpaRepository<GeneratedUiVersion, String> {
    Optional<GeneratedUiVersion> findByUiIdAndVersion(String uiId, Integer version);
    void deleteByUiId(String uiId);
}
