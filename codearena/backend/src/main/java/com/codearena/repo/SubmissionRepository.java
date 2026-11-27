package com.codearena.repo;

import com.codearena.domain.Submission;
import com.codearena.domain.SubmissionStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    /** Atomically takes a queued submission; returns 0 if another worker/instance already has it. */
    @Transactional @Modifying
    @Query("update Submission s set s.status = com.codearena.domain.SubmissionStatus.RUNNING, s.startedAt = :now " +
           "where s.id = :id and s.status = com.codearena.domain.SubmissionStatus.QUEUED")
    int claim(@Param("id") Long id, @Param("now") Instant now);

    @Query("select s from Submission s join fetch s.problem where s.id = :id")
    Optional<Submission> findForJudge(@Param("id") Long id);

    @Query("select s from Submission s join fetch s.problem where s.user.id = :uid order by s.createdAt desc")
    List<Submission> findMine(@Param("uid") Long uid, Pageable p);

    @Query("select s from Submission s join fetch s.problem where s.user.id = :uid and s.problem.id = :pid order by s.createdAt desc")
    List<Submission> findMineForProblem(@Param("uid") Long uid, @Param("pid") Long pid, Pageable p);

    long countByUserIdAndCreatedAtAfter(Long userId, Instant after);

    @Query("select distinct s.problem.id from Submission s where s.user.id = :uid and s.status = com.codearena.domain.SubmissionStatus.ACCEPTED")
    Set<Long> solvedProblemIds(@Param("uid") Long uid);

    @Query("select s from Submission s join fetch s.user where s.contestId = :cid and s.status in :statuses order by s.createdAt asc")
    List<Submission> findForLeaderboard(@Param("cid") Long contestId, @Param("statuses") Collection<SubmissionStatus> statuses);

    List<Submission> findTop50ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(SubmissionStatus status, Instant before);
    List<Submission> findTop50ByStatusAndStartedAtBefore(SubmissionStatus status, Instant before);
}
