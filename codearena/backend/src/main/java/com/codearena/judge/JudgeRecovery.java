package com.codearena.judge;

import com.codearena.domain.SubmissionStatus;
import com.codearena.repo.SubmissionRepository;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Safety net: re-enqueues submissions orphaned by restarts, a full queue, or sandbox outages. */
@Component
public class JudgeRecovery {
    private static final Logger log = LoggerFactory.getLogger(JudgeRecovery.class);
    private final SubmissionRepository submissions;
    private final JudgeWorker worker;

    public JudgeRecovery(SubmissionRepository submissions, JudgeWorker worker) { this.submissions = submissions; this.worker = worker; }

    @Scheduled(fixedDelay = 15_000, initialDelay = 10_000)
    public void sweep() {
        Instant now = Instant.now();
        // Stuck mid-judging (e.g. the API crashed): put back in the queue.
        for (var s : submissions.findTop50ByStatusAndStartedAtBefore(SubmissionStatus.RUNNING, now.minus(Duration.ofMinutes(5)))) {
            s.setStatus(SubmissionStatus.QUEUED); s.setStartedAt(null); submissions.save(s);
        }
        for (var s : submissions.findTop50ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(SubmissionStatus.QUEUED, now.minusSeconds(20))) {
            try { worker.judge(s.getId()); }
            catch (RuntimeException e) { log.debug("Queue full, will retry submission {}", s.getId()); break; }
        }
    }
}
