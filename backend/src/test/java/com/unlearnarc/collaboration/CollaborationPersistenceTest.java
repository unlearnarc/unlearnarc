package com.unlearnarc.collaboration;

import com.unlearnarc.collaboration.CollaborationModels.*;
import com.unlearnarc.skill.entity.Skill;
import com.unlearnarc.skill.repository.SkillRepository;
import com.unlearnarc.user.entity.User;
import com.unlearnarc.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest @ActiveProfiles("test") @Import(CollaborationService.class)
class CollaborationPersistenceTest {
    @Autowired CollaborationService service;
    @Autowired UserRepository users;
    @Autowired SkillRepository skills;
    @Autowired CollaborationMemberRepository members;
    @Autowired CollaborationNotificationRepository notifications;
    @Autowired jakarta.persistence.EntityManager em;
    String owner, learner, outsider, skill1, skill2;
    @BeforeEach void seed() {
        owner = account("Owner"); learner = account("Learner"); outsider = account("Outsider");
        skill1 = skill("React"); skill2 = skill("Java");
    }
    String account(String name) {
        String email = UUID.randomUUID() + "@example.test";
        users.saveAndFlush(User.builder().name(name).email(email).build()); return email;
    }
    String skill(String name) { return skills.saveAndFlush(Skill.builder().name(name).level(Skill.SkillLevel.BEGINNER).build()).getId(); }
    IdeaView create() { return service.create(owner, new IdeaInput("Campus app", "Build and learn together", "LEARNING", Set.of(skill1, skill2))); }
    @Test void matchingIsOptInDeduplicatedAndExcludesOwnerAndInactiveUsers() {
        assertFalse(service.profile(learner).available());
        service.saveProfile(learner, new ProfileInput(true, Set.of(skill1, skill2)));
        service.saveProfile(owner, new ProfileInput(true, Set.of(skill1)));
        service.saveProfile(outsider, new ProfileInput(false, Set.of(skill1)));
        String inactive = account("Inactive"); service.saveProfile(inactive, new ProfileInput(true, Set.of(skill1)));
        users.findByEmail(inactive).orElseThrow().setIsActive(false); users.flush();
        var i = create(); em.flush(); em.clear();
        assertEquals(1, service.unread(learner)); assertEquals(0, service.unread(owner)); assertEquals(0, service.unread(outsider));
        assertEquals(1, notifications.count());
        assertEquals(i.id(), service.notifications(learner, 0).getContent().get(0).ideaId());
        assertEquals(1, service.browse(learner, "OPEN", skill1, false, 0).getTotalElements());
        service.saveProfile(learner, new ProfileInput(false, Set.of(skill1))); create();
        assertEquals(1, service.unread(learner));
    }
    @Test void joinReviewAndPrivateWorkspacePersistWithoutDuplicateRequests() {
        var i = create(); service.join(learner, i.id(), new JoinInput("I can build the UI"));
        service.join(learner, i.id(), new JoinInput("Retry")); em.flush();
        assertEquals(1, members.count()); assertEquals(1, service.unread(owner));
        assertThrows(EntityNotFoundException.class, () -> service.updates(learner, i.id(), 0));
        assertThrows(EntityNotFoundException.class, () -> service.addUpdate(outsider, i.id(), new UpdateInput("Intrusion", null)));
        var request = service.detail(owner, i.id()).members().get(0);
        assertTrue(service.detail(outsider, i.id()).members().isEmpty());
        assertThrows(EntityNotFoundException.class, () -> service.decide(outsider, i.id(), request.id(), new DecisionInput("ACCEPTED")));
        service.decide(owner, i.id(), request.id(), new DecisionInput("ACCEPTED"));
        service.decide(owner, i.id(), request.id(), new DecisionInput("ACCEPTED"));
        service.addUpdate(learner, i.id(), new UpdateInput("Built a prototype", "https://example.test/demo"));
        em.flush(); em.clear();
        assertTrue(service.detail(learner, i.id()).teamMember()); assertEquals(1, service.unread(learner));
        assertEquals(1, service.browse(learner, "", "", true, 0).getTotalElements());
        assertEquals("Built a prototype", service.updates(owner, i.id(), 0).getContent().get(0).body());
        service.status(owner, i.id(), new StatusInput("COMPLETED"));
        assertThrows(IllegalStateException.class, () -> service.addUpdate(learner, i.id(), new UpdateInput("After completion", null)));
        assertThrows(IllegalStateException.class, () -> service.join(outsider, i.id(), new JoinInput("Late join")));
    }
    @Test void profileLinksRespectExistingSharingAndMessagesStayPrivate() {
        var u = users.findByEmail(owner).orElseThrow(); u.setProfileShareToken(UUID.randomUUID().toString()); users.flush();
        var i = create(); assertEquals(u.getProfileShareToken(), i.owner().profileToken());
        u.setProfileShareToken(null); users.flush(); assertNull(service.detail(learner, i.id()).idea().owner().profileToken());
        service.join(learner, i.id(), new JoinInput("Private intro"));
        var member = service.detail(owner, i.id()).members().get(0);
        service.decide(owner, i.id(), member.id(), new DecisionInput("ACCEPTED"));
        assertEquals("", service.detail(outsider, i.id()).members().get(0).message());
        assertThrows(IllegalArgumentException.class, () -> service.addUpdate(learner, i.id(), new UpdateInput("Bad link", "javascript:alert(1)")));
        assertThrows(IllegalArgumentException.class, () -> service.saveProfile(learner, new ProfileInput(true, Set.of("missing"))));
        assertThrows(IllegalArgumentException.class, () -> service.create(owner, new IdeaInput("Bad", "Unknown skill", "LEARNING", Set.of("missing"))));
    }
    @Test void notificationsAreOwnedAndReadIsIdempotent() {
        service.saveProfile(learner, new ProfileInput(true, Set.of(skill1))); create();
        var n = service.notifications(learner, 0).getContent().get(0);
        assertThrows(EntityNotFoundException.class, () -> service.read(outsider, n.id()));
        service.read(learner, n.id()); service.read(learner, n.id()); em.flush(); em.clear();
        assertEquals(0, service.unread(learner)); assertTrue(service.notifications(learner, 0).getContent().get(0).seen());
    }
}
