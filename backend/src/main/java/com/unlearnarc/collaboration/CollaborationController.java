package com.unlearnarc.collaboration;

import com.unlearnarc.common.ApiResponse;
import com.unlearnarc.collaboration.CollaborationModels.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/collaborate") @PreAuthorize("hasRole('USER')") @RequiredArgsConstructor
public class CollaborationController {
    private final CollaborationService service;
    @GetMapping("/profile") public ApiResponse<ProfileInput> profile(Authentication a) { return ApiResponse.ok(service.profile(a.getName()), "Collaboration profile fetched"); }
    @PutMapping("/profile") public ApiResponse<ProfileInput> profile(Authentication a, @Valid @RequestBody ProfileInput r) { return ApiResponse.ok(service.saveProfile(a.getName(), r), "Collaboration profile saved"); }
    @GetMapping("/ideas") public ApiResponse<Page<IdeaView>> ideas(Authentication a, @RequestParam(defaultValue = "") String status, @RequestParam(defaultValue = "") String skill, @RequestParam(defaultValue = "false") boolean mine, @RequestParam(defaultValue = "0") int page) { return ApiResponse.ok(service.browse(a.getName(), status, skill, mine, page), "Ideas fetched"); }
    @PostMapping("/ideas") public ApiResponse<IdeaView> create(Authentication a, @Valid @RequestBody IdeaInput r) { return ApiResponse.ok(service.create(a.getName(), r), "Idea posted"); }
    @GetMapping("/ideas/{id}") public ApiResponse<Detail> detail(Authentication a, @PathVariable String id) { return ApiResponse.ok(service.detail(a.getName(), id), "Idea fetched"); }
    @PostMapping("/ideas/{id}/requests") public ApiResponse<Void> join(Authentication a, @PathVariable String id, @Valid @RequestBody JoinInput r) { service.join(a.getName(), id, r); return ApiResponse.ok(null, "Request sent"); }
    @PutMapping("/ideas/{id}/requests/{memberId}") public ApiResponse<Void> decide(Authentication a, @PathVariable String id, @PathVariable String memberId, @Valid @RequestBody DecisionInput r) { service.decide(a.getName(), id, memberId, r); return ApiResponse.ok(null, "Request reviewed"); }
    @PutMapping("/ideas/{id}/status") public ApiResponse<Void> status(Authentication a, @PathVariable String id, @Valid @RequestBody StatusInput r) { service.status(a.getName(), id, r); return ApiResponse.ok(null, "Project status updated"); }
    @GetMapping("/ideas/{id}/updates") public ApiResponse<Page<UpdateView>> updates(Authentication a, @PathVariable String id, @RequestParam(defaultValue = "0") int page) { return ApiResponse.ok(service.updates(a.getName(), id, page), "Team updates fetched"); }
    @PostMapping("/ideas/{id}/updates") public ApiResponse<Void> update(Authentication a, @PathVariable String id, @Valid @RequestBody UpdateInput r) { service.addUpdate(a.getName(), id, r); return ApiResponse.ok(null, "Team update posted"); }
    @GetMapping("/notifications") public ApiResponse<Page<NotificationView>> notifications(Authentication a, @RequestParam(defaultValue = "0") int page) { return ApiResponse.ok(service.notifications(a.getName(), page), "Notifications fetched"); }
    @GetMapping("/notifications/unread") public ApiResponse<Long> unread(Authentication a) { return ApiResponse.ok(service.unread(a.getName()), "Unread count fetched"); }
    @PutMapping("/notifications/{id}/read") public ApiResponse<Void> read(Authentication a, @PathVariable String id) { service.read(a.getName(), id); return ApiResponse.ok(null, "Notification read"); }
}
