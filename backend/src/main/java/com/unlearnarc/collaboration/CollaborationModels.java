package com.unlearnarc.collaboration;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class CollaborationModels {
    private CollaborationModels() {}
    public record ProfileInput(boolean available, @NotNull @Size(max = 30) Set<@NotBlank String> skillIds) {}
    public record IdeaInput(@NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 5000) String description,
        @NotNull @Pattern(regexp = "LEARNING|PORTFOLIO|STARTUP") String goal,
        @NotEmpty @Size(max = 15) Set<@NotBlank String> skillIds) {}
    public record JoinInput(@NotBlank @Size(max = 1000) String message) {}
    public record DecisionInput(@NotNull @Pattern(regexp = "ACCEPTED|REJECTED") String status) {}
    public record StatusInput(@NotNull @Pattern(regexp = "OPEN|BUILDING|COMPLETED|CLOSED") String status) {}
    public record UpdateInput(@NotBlank @Size(max = 3000) String body, @Size(max = 1000) String link) {}
    public record SkillView(String id, String name, String level) {}
    // Deliberate allowlist: no email, private account fields or new sharing mechanism.
    public record Person(String id, String name, String profileToken) {}
    public record IdeaView(String id, String title, String description, String goal, String status,
        Person owner, List<SkillView> skills, Instant createdAt) {}
    public record MemberView(String id, Person person, String status, String message) {}
    public record Detail(IdeaView idea, boolean owner, boolean teamMember, String myRequest,
        List<MemberView> members) {}
    public record UpdateView(String id, Person author, String body, String link, Instant createdAt) {}
    public record NotificationView(String id, String ideaId, String message, boolean seen, Instant createdAt) {}
}
