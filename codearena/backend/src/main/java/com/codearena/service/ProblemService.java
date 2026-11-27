package com.codearena.service;

import com.codearena.domain.*;
import com.codearena.dto.Dtos.*;
import com.codearena.repo.*;
import com.codearena.security.AuthUser;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProblemService {
    private final ProblemRepository problems;
    private final TestCaseRepository tests;
    private final SubmissionRepository submissions;
    private final ContestProblemRepository contestProblems;
    private final UserRepository users;

    public ProblemService(ProblemRepository problems, TestCaseRepository tests, SubmissionRepository submissions,
                          ContestProblemRepository contestProblems, UserRepository users) {
        this.problems = problems; this.tests = tests; this.submissions = submissions;
        this.contestProblems = contestProblems; this.users = users;
    }

    @Transactional(readOnly = true)
    public List<ProblemSummary> list(AuthUser viewer, Difficulty difficulty) {
        Set<Long> solved = viewer == null ? Set.of() : submissions.solvedProblemIds(viewer.id());
        return problems.findByPublishedTrueOrderByIdAsc().stream()
                .filter(p -> difficulty == null || p.getDifficulty() == difficulty)
                .map(p -> new ProblemSummary(p.getId(), p.getSlug(), p.getTitle(), p.getDifficulty(), true, solved.contains(p.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProblemSummary> listAll() {
        return problems.findAllByOrderByIdDesc().stream()
                .map(p -> new ProblemSummary(p.getId(), p.getSlug(), p.getTitle(), p.getDifficulty(), p.isPublished(), false)).toList();
    }

    @Transactional(readOnly = true)
    public ProblemDetail get(String slug, AuthUser viewer) {
        Problem p = problems.findBySlug(slug).orElseThrow(ProblemService::notFound);
        boolean admin = viewer != null && viewer.isAdmin();
        if (!p.isPublished() && !admin && !(viewer != null && contestProblems.hasActiveAccess(p.getId(), viewer.id(), Instant.now())))
            throw notFound();
        List<SampleDto> samples = tests.findByProblemIdOrderByPositionAsc(p.getId()).stream().filter(TestCase::isSample)
                .map(t -> new SampleDto(t.getInput(), t.getExpectedOutput())).toList();
        return new ProblemDetail(p.getId(), p.getSlug(), p.getTitle(), p.getStatement(), p.getDifficulty(),
                p.getTimeLimitMs(), p.getMemoryLimitKb(), p.isPublished(), samples);
    }

    @Transactional
    public ProblemSummary create(AuthUser admin, ProblemRequest r) {
        if (problems.existsBySlug(r.slug())) throw new ApiException(HttpStatus.CONFLICT, "A problem with this slug already exists.");
        Problem p = new Problem();
        p.setSlug(r.slug()); p.setTitle(r.title().trim()); p.setStatement(r.statement()); p.setDifficulty(r.difficulty());
        p.setTimeLimitMs(r.timeLimitMs()); p.setMemoryLimitKb(r.memoryLimitKb()); p.setPublished(r.published());
        p.setCreatedBy(users.getReferenceById(admin.id()));
        problems.save(p);
        int pos = 0;
        for (TestCaseRequest t : r.tests()) {
            TestCase tc = new TestCase();
            tc.setProblem(p); tc.setInput(t.input()); tc.setExpectedOutput(t.expectedOutput()); tc.setSample(t.sample()); tc.setPosition(pos++);
            tests.save(tc);
        }
        return new ProblemSummary(p.getId(), p.getSlug(), p.getTitle(), p.getDifficulty(), p.isPublished(), false);
    }

    @Transactional
    public void setPublished(Long id, boolean value) {
        problems.findById(id).orElseThrow(ProblemService::notFound).setPublished(value);
    }

    private static ApiException notFound() { return new ApiException(HttpStatus.NOT_FOUND, "Problem not found."); }
}
