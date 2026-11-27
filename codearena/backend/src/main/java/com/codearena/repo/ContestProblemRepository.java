package com.codearena.repo;

import com.codearena.domain.ContestProblem;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContestProblemRepository extends JpaRepository<ContestProblem, Long> {
    @Query("select cp from ContestProblem cp join fetch cp.problem where cp.contest.id = :cid order by cp.position")
    List<ContestProblem> findByContest(@Param("cid") Long contestId);

    boolean existsByContestIdAndProblemId(Long contestId, Long problemId);

    /** True if the user has joined a currently-open published contest that contains this problem. */
    @Query("select count(cp) > 0 from ContestProblem cp, Participation pt " +
           "where cp.problem.id = :pid and pt.contest.id = cp.contest.id and pt.user.id = :uid " +
           "and cp.contest.published = true and cp.contest.startsAt <= :now and cp.contest.endsAt > :now")
    boolean hasActiveAccess(@Param("pid") Long problemId, @Param("uid") Long userId, @Param("now") Instant now);
}
