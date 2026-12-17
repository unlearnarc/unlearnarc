package com.unlearnarc.user.service;

import com.unlearnarc.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nightly self-heal: recomputes every user's cached {@code points} and {@code rank}
 * from the authoritative quiz (test_result) + contest (contest_participant) tables
 * directly in MySQL 8 without loading user entities into JVM memory.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LeaderboardRecomputeJob {

    private final UserRepository userRepo;

    /** Runs nightly (default 03:15 server time). Override via app.leaderboard.recompute-cron. */
    @Scheduled(cron = "${app.leaderboard.recompute-cron:0 15 3 * * *}")
    @Transactional
    public void recompute() {
        long started = System.currentTimeMillis();
        int pointsUpdated = userRepo.recomputeAllPoints();
        int ranksUpdated = userRepo.recomputeAllRanks();

        log.info("[LEADERBOARD] recompute done: {} points updated, {} ranks updated in {} ms",
                pointsUpdated, ranksUpdated, System.currentTimeMillis() - started);
    }
}
