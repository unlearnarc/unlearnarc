package com.unlearnarc.user.controller;

import com.unlearnarc.common.ApiResponse;
import com.unlearnarc.user.service.LearningPreferencesService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/v1/user-auth/me")
@RequiredArgsConstructor @PreAuthorize("hasAnyRole('USER','ADMIN')")
public class LearningPreferencesController {
    private final LearningPreferencesService service;
    @PutMapping("/learning-preferences")
    public ResponseEntity<ApiResponse<Focus>> focus(Authentication auth, @Valid @RequestBody Focus request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.ok(
                new Focus(service.setFocus(auth.getName(), request.focusOwnProgress())), "Learning preferences saved"));
    }
    @GetMapping("/learning-days")
    public ResponseEntity<ApiResponse<List<LearningPreferencesService.Day>>> days(Authentication auth) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.ok(service.calendar(auth.getName()), "Learning journal fetched"));
    }
    @PutMapping("/learning-days/today")
    public ResponseEntity<ApiResponse<LearningPreferencesService.Day>> today(Authentication auth, @Valid @RequestBody Entry request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.ok(
                service.saveToday(auth.getName(), request.restDay(), request.reflection()), "Learning day saved"));
    }
    public record Focus(@NotNull Boolean focusOwnProgress) {}
    public record Entry(@NotNull Boolean restDay, @NotNull @Size(max = 500) String reflection) {}
}
