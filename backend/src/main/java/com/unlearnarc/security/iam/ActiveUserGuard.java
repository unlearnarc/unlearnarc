package com.unlearnarc.security.iam;

import com.unlearnarc.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Lets an administrator's "disable" take effect on sessions that are already open. Learner tokens are
 * checked against the database, remembered for a short time so this is not a query on every request.
 */
@Component
@RequiredArgsConstructor
public class ActiveUserGuard {

    private static final long TTL_MS = 30_000;
    private static final int MAX_ENTRIES = 10_000;

    private record Entry(boolean active, long expiresAt) {}

    private final UserRepository userRepository;
    private final ConcurrentHashMap<String, Entry> cache = new ConcurrentHashMap<>();

    public boolean isActive(String email) {
        long now = System.currentTimeMillis();
        Entry cached = cache.get(email);
        if (cached != null && cached.expiresAt > now) return cached.active;
        // Unknown accounts keep working as before; only a row marked inactive is refused.
        boolean active = userRepository.findByEmail(email).map(u -> !Boolean.FALSE.equals(u.getIsActive())).orElse(true);
        if (cache.size() > MAX_ENTRIES) cache.clear();
        cache.put(email, new Entry(active, now + TTL_MS));
        return active;
    }

    /** Forget what is known about an account, e.g. right after an administrator changes it. */
    public void forget(String email) {
        cache.remove(email);
    }
}
