package com.codearena.service;

import com.codearena.domain.*;
import com.codearena.dto.Dtos.*;
import com.codearena.judge.JudgeWorker;
import com.codearena.judge.Languages;
import com.codearena.repo.*;
import com.codearena.security.AuthUser;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class SubmissionService {
    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);
    private final SubmissionRepository submissions;
    private final ProblemRepository problems;
    private final UserRepository users;
    private final ContestRepository contests;
    private final ContestProblemRepository contestProblems;
    private final ParticipationRepository participations;
    private final JudgeWorker worker;

    public SubmissionService(SubmissionRepository submissions, ProblemRepository problems, UserRepository users,
                             ContestRepository contests, ContestProblemRepository contestProblems,
                             ParticipationRepository participations, JudgeWorker worker) {
        this.submissions = submissions; this.problems = problems; this.users = users; this.contests = contests;
        this.contestProblems = contestProblems; this.participations = participations; this.worker = worker;
    }

    @Transactional
    public SubmissionDto submit(AuthUser au, SubmitRequest r) {
        if (Languages.get(r.language()) == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported language.");
        Problem p = problems.findById(r.problemId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Problem not found."));
        checkAccess(au, p, r.contestId());
        if (submissions.countByUserIdAndCreatedAtAfter(au.id(), Instant.now().minusSeconds(10)) >= 3)
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "You're submitting too fast. Wait a few seconds.");

        Submission s = new Submission();
        s.setUser(users.getReferenceById(au.id())); s.setProblem(p); s.setContestId(r.contestId());
        s.setLanguage(r.language()); s.setSourceCode(r.sourceCode());
        submissions.save(s);

        Long id = s.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                try { worker.judge(id); }
                catch (RuntimeException e) { log.warn("Judge queue full; submission {} stays queued for recovery", id); }
            }
        });
        return dto(s, true);
    }

    @Transactional(readOnly = true)
    public SubmissionDto get(AuthUser au, Long id) {
        Submission s = submissions.findForJudge(id).filter(x -> x.getUser().getId().equals(au.id()) || au.isAdmin())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Submission not found."));
        return dto(s, true);
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> mine(AuthUser au, Long problemId) {
        var page = PageRequest.of(0, 30);
        var list = problemId == null ? submissions.findMine(au.id(), page) : submissions.findMineForProblem(au.id(), problemId, page);
        return list.stream().map(s -> dto(s, false)).toList();
    }

    private void checkAccess(AuthUser au, Problem p, Long contestId) {
        if (contestId == null) {
            if (!p.isPublished() && !au.isAdmin()) throw new ApiException(HttpStatus.NOT_FOUND, "Problem not found.");
            return;
        }
        Contest c = contests.findById(contestId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contest not found."));
        if (!contestProblems.existsByContestIdAndProblemId(contestId, p.getId()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "That problem isn't part of this contest.");
        Participation part = participations.findByContestIdAndUserId(contestId, au.id())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Join the contest before submitting."));
        Instant now = Instant.now();
        if (now.isBefore(c.getStartsAt()) || !now.isBefore(c.deadlineFor(part)))
            throw new ApiException(HttpStatus.CONFLICT, "This contest isn't accepting submissions right now.");
    }

    private SubmissionDto dto(Submission s, boolean withSource) {
        return new SubmissionDto(s.getId(), s.getProblem().getId(), s.getProblem().getSlug(), s.getProblem().getTitle(),
                s.getContestId(), s.getLanguage(), s.getStatus(), s.getPassed(), s.getTotal(), s.getTimeMs(), s.getMemoryKb(),
                s.getMessage(), s.getCreatedAt(), withSource ? s.getSourceCode() : null);
    }
}
