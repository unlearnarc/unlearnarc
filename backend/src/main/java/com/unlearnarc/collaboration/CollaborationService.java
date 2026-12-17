package com.unlearnarc.collaboration;

import com.unlearnarc.collaboration.CollaborationModels.*;
import com.unlearnarc.skill.repository.SkillRepository;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional(readOnly = true)
public class CollaborationService {
    private final UserRepository users;
    private final SkillRepository skills;
    private final CollaborationProfileRepository profiles;
    private final CollaborationIdeaRepository ideas;
    private final CollaborationMemberRepository members;
    private final CollaborationUpdateRepository updates;
    private final CollaborationNotificationRepository notifications;

    private User user(String email) {
        return users.findByEmail(email).filter(u -> Boolean.TRUE.equals(u.getIsActive()))
            .orElseThrow(() -> new EntityNotFoundException("Student unavailable"));
    }
    private User lockUser(String email) { return users.lockForContestScoring(user(email).getId()).orElseThrow(); }
    private CollaborationIdea idea(String id) { return ideas.findById(id).orElseThrow(() -> new EntityNotFoundException("Idea unavailable")); }
    private CollaborationIdea lockIdea(String id) { return ideas.lock(id).orElseThrow(() -> new EntityNotFoundException("Idea unavailable")); }
    private void validateSkills(Set<String> ids) {
        if (skills.findAllById(ids).size() != ids.size()) throw new IllegalArgumentException("Choose skills from the existing catalog");
    }
    private Person person(String id) {
        return users.findById(id).filter(u -> Boolean.TRUE.equals(u.getIsActive()))
            .map(u -> new Person(u.getId(), u.getName(), u.getProfileShareToken()))
            .orElse(new Person(id, "Unavailable student", null));
    }
    private IdeaView view(CollaborationIdea i) {
        return new IdeaView(i.getId(), i.getTitle(), i.getDescription(), i.getGoal(), i.getStatus(), person(i.getOwnerId()),
            skills.findAllById(i.getSkillIds()).stream().map(s -> new SkillView(s.getId(), s.getName(), s.getLevel().name()))
                .sorted(Comparator.comparing(SkillView::name).thenComparing(SkillView::id)).toList(), i.getCreatedAt());
    }
    private boolean team(CollaborationIdea i, String uid) {
        return i.getOwnerId().equals(uid) || members.findByIdeaIdAndUserId(i.getId(), uid).filter(m -> m.getStatus().equals("ACCEPTED")).isPresent();
    }
    private void requireOwner(CollaborationIdea i, String uid) {
        if (!i.getOwnerId().equals(uid)) throw new EntityNotFoundException("Owned idea unavailable");
    }
    private void requireTeam(CollaborationIdea i, String uid) {
        if (!team(i, uid)) throw new EntityNotFoundException("Team workspace unavailable");
    }
    private void notify(String uid, String ideaId, String message) {
        var n = new CollaborationNotification(); n.setUserId(uid); n.setIdeaId(ideaId); n.setMessage(message); notifications.save(n);
    }
    public ProfileInput profile(String email) {
        return profiles.findById(user(email).getId()).map(p -> new ProfileInput(p.isAvailable(), Set.copyOf(p.getSkillIds())))
            .orElse(new ProfileInput(false, Set.of()));
    }
    @Transactional public ProfileInput saveProfile(String email, ProfileInput input) {
        var u = lockUser(email); validateSkills(input.skillIds());
        var p = profiles.findById(u.getId()).orElseGet(CollaborationProfile::new);
        p.setUserId(u.getId()); p.setAvailable(input.available()); p.setSkillIds(new HashSet<>(input.skillIds())); profiles.save(p);
        return input;
    }
    public Page<IdeaView> browse(String email, String status, String skill, boolean mine, int page) {
        return ideas.browse(user(email).getId(), status, skill, mine, PageRequest.of(Math.max(0, page), 20)).map(this::view);
    }
    @Transactional public IdeaView create(String email, IdeaInput input) {
        var u = lockUser(email); validateSkills(input.skillIds());
        var i = new CollaborationIdea(); i.setOwnerId(u.getId()); i.setTitle(input.title().trim());
        i.setDescription(input.description().trim()); i.setGoal(input.goal()); i.setSkillIds(new HashSet<>(input.skillIds()));
        ideas.saveAndFlush(i);
        // DISTINCT matching users means one durable notification even when several skills overlap.
        profiles.matchingUsers(i.getSkillIds(), u.getId()).forEach(uid -> notify(uid, i.getId(), "A new idea matches your collaboration skills"));
        return view(i);
    }
    public Detail detail(String email, String id) {
        var uid = user(email).getId(); var i = idea(id); boolean owner = i.getOwnerId().equals(uid);
        boolean inTeam = team(i, uid);
        var own = members.findByIdeaIdAndUserId(id, uid).map(CollaborationMember::getStatus).orElse(null);
        // Request messages stay between the applicant and owner, not the whole team or idea feed.
        var roster = members.findByIdeaIdOrderByCreatedAtAsc(id).stream()
            .filter(m -> owner || m.getStatus().equals("ACCEPTED") || m.getUserId().equals(uid))
            .map(m -> new MemberView(m.getId(), person(m.getUserId()), m.getStatus(), owner || m.getUserId().equals(uid) ? m.getMessage() : "")).toList();
        return new Detail(view(i), owner, inTeam, own, roster);
    }
    @Transactional public void join(String email, String id, JoinInput input) {
        var uid = user(email).getId(); var i = lockIdea(id);
        if (!i.getStatus().equals("OPEN")) throw new IllegalStateException("This idea is not accepting requests");
        if (i.getOwnerId().equals(uid)) throw new IllegalArgumentException("You already own this idea");
        if (members.findByIdeaIdAndUserId(id, uid).isPresent()) return;
        var m = new CollaborationMember(); m.setIdeaId(id); m.setUserId(uid); m.setMessage(input.message().trim()); members.save(m);
        notify(i.getOwnerId(), id, "A student requested to join your idea");
    }
    @Transactional public void decide(String email, String id, String memberId, DecisionInput input) {
        var i = lockIdea(id); requireOwner(i, user(email).getId());
        if (!Set.of("OPEN", "BUILDING").contains(i.getStatus())) throw new IllegalStateException("This project is no longer accepting teammates");
        var m = members.findById(memberId).filter(x -> x.getIdeaId().equals(id)).orElseThrow(() -> new EntityNotFoundException("Request unavailable"));
        if (m.getStatus().equals(input.status())) return;
        if (!m.getStatus().equals("REQUESTED")) throw new IllegalStateException("This request was already reviewed");
        m.setStatus(input.status()); notify(m.getUserId(), id, input.status().equals("ACCEPTED") ? "You have been accepted into a project team" : "Your collaboration request was reviewed");
    }
    @Transactional public void status(String email, String id, StatusInput input) {
        var i = lockIdea(id); requireOwner(i, user(email).getId()); i.setStatus(input.status());
    }
    public Page<UpdateView> updates(String email, String id, int page) {
        requireTeam(idea(id), user(email).getId());
        return updates.findByIdeaIdOrderByCreatedAtDesc(id, PageRequest.of(Math.max(0, page), 30))
            .map(u -> new UpdateView(u.getId(), person(u.getAuthorId()), u.getBody(), u.getLink(), u.getCreatedAt()));
    }
    @Transactional public void addUpdate(String email, String id, UpdateInput input) {
        var uid = user(email).getId(); var i = lockIdea(id); requireTeam(i, uid);
        if (Set.of("COMPLETED", "CLOSED").contains(i.getStatus())) throw new IllegalStateException("Reopen the project before adding updates");
        String link = input.link() == null || input.link().isBlank() ? null : input.link().trim();
        if (link != null) {
            URI uri;
            try { uri = URI.create(link); } catch (Exception e) { throw new IllegalArgumentException("Use an absolute HTTPS project link"); }
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null)
                throw new IllegalArgumentException("Use an absolute HTTPS project link");
        }
        var u = new CollaborationUpdate(); u.setIdeaId(id); u.setAuthorId(uid); u.setBody(input.body().trim()); u.setLink(link); updates.save(u);
    }
    public Page<NotificationView> notifications(String email, int page) {
        return notifications.findByUserIdOrderByCreatedAtDesc(user(email).getId(), PageRequest.of(Math.max(0, page), 30))
            .map(n -> new NotificationView(n.getId(), n.getIdeaId(), n.getMessage(), n.isSeen(), n.getCreatedAt()));
    }
    public long unread(String email) { return notifications.countByUserIdAndSeenFalse(user(email).getId()); }
    @Transactional public void read(String email, String id) {
        var n = notifications.findByIdAndUserId(id, user(email).getId()).orElseThrow(() -> new EntityNotFoundException("Notification unavailable")); n.setSeen(true);
    }
}
