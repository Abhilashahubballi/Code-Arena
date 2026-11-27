package com.codearena.service;

import com.codearena.domain.*;
import com.codearena.dto.Dtos.*;
import com.codearena.repo.*;
import com.codearena.security.AuthUser;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContestService {
    private static final List<SubmissionStatus> RANKED =
            List.of(SubmissionStatus.ACCEPTED, SubmissionStatus.WRONG_ANSWER, SubmissionStatus.TIME_LIMIT, SubmissionStatus.RUNTIME_ERROR);

    private final ContestRepository contests;
    private final ContestProblemRepository contestProblems;
    private final ParticipationRepository participations;
    private final ProblemRepository problems;
    private final SubmissionRepository submissions;
    private final UserRepository users;

    public ContestService(ContestRepository contests, ContestProblemRepository contestProblems, ParticipationRepository participations,
                          ProblemRepository problems, SubmissionRepository submissions, UserRepository users) {
        this.contests = contests; this.contestProblems = contestProblems; this.participations = participations;
        this.problems = problems; this.submissions = submissions; this.users = users;
    }

    @Transactional(readOnly = true)
    public List<ContestSummary> list(AuthUser viewer) {
        var list = viewer != null && viewer.isAdmin() ? contests.findAllByOrderByStartsAtDesc() : contests.findByPublishedTrueOrderByStartsAtDesc();
        return list.stream().map(ContestService::summary).toList();
    }

    @Transactional(readOnly = true)
    public ContestDetail get(Long id, AuthUser viewer) {
        Contest c = visible(id, viewer);
        Participation part = viewer == null ? null : participations.findByContestIdAndUserId(id, viewer.id()).orElse(null);
        boolean admin = viewer != null && viewer.isAdmin();
        Instant now = Instant.now();
        // Problems stay hidden until the contest opens (admins always see them).
        List<ContestProblemDto> ps = (admin || !now.isBefore(c.getStartsAt()))
                ? contestProblems.findByContest(id).stream().map(cp -> new ContestProblemDto(cp.getProblem().getId(),
                        cp.getProblem().getSlug(), cp.getProblem().getTitle(), cp.getProblem().getDifficulty(), cp.getPoints())).toList()
                : List.of();
        return new ContestDetail(summary(c), c.getDescription(), part != null, part == null ? null : c.deadlineFor(part), now, ps);
    }

    /** Joining starts the personal timer (assessments) and unlocks submissions. Idempotent. */
    @Transactional
    public ContestDetail join(AuthUser au, Long id) {
        Contest c = visible(id, au);
        Instant now = Instant.now();
        if (now.isBefore(c.getStartsAt())) throw new ApiException(HttpStatus.CONFLICT, "This contest hasn't started yet.");
        if (!now.isBefore(c.getEndsAt())) throw new ApiException(HttpStatus.CONFLICT, "This contest has ended.");
        if (participations.findByContestIdAndUserId(id, au.id()).isEmpty()) {
            Participation p = new Participation();
            p.setContest(c); p.setUser(users.getReferenceById(au.id()));
            try { participations.saveAndFlush(p); }
            catch (org.springframework.dao.DataIntegrityViolationException ignored) { /* double-click: already joined */ }
        }
        return get(id, au);
    }

    @Transactional(readOnly = true)
    public List<LeaderRow> leaderboard(Long id, AuthUser viewer) {
        Contest c = visible(id, viewer);
        Map<Long, Integer> points = contestProblems.findByContest(id).stream()
                .collect(Collectors.toMap(cp -> cp.getProblem().getId(), ContestProblem::getPoints));
        Map<Long, Instant> starts = new HashMap<>();
        for (Participation p : participations.findByContestId(id))
            starts.put(p.getUser().getId(), c.getKind() == ContestKind.ASSESSMENT ? p.getStartedAt() : c.getStartsAt());
        List<Leaderboard.Entry> entries = submissions.findForLeaderboard(id, RANKED).stream()
                .map(s -> new Leaderboard.Entry(s.getUser().getId(), s.getUser().getName(), s.getProblem().getId(), s.getStatus(), s.getCreatedAt()))
                .toList();
        return Leaderboard.compute(entries, points, starts);
    }

    @Transactional
    public ContestSummary create(AuthUser admin, ContestRequest r) {
        if (!r.endsAt().isAfter(r.startsAt())) throw new ApiException(HttpStatus.BAD_REQUEST, "The contest must end after it starts.");
        if (r.kind() == ContestKind.ASSESSMENT && r.durationMinutes() == null)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Assessments need a duration in minutes.");
        Contest c = new Contest();
        c.setTitle(r.title().trim()); c.setDescription(r.description()); c.setKind(r.kind());
        c.setStartsAt(r.startsAt()); c.setEndsAt(r.endsAt());
        c.setDurationMinutes(r.kind() == ContestKind.ASSESSMENT ? r.durationMinutes() : null);
        c.setPublished(r.published()); c.setCreatedBy(users.getReferenceById(admin.id()));
        contests.save(c);
        int pos = 0;
        for (ContestProblemRequest pr : r.problems()) {
            Problem p = problems.findById(pr.problemId()).orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Problem " + pr.problemId() + " doesn't exist."));
            ContestProblem cp = new ContestProblem();
            cp.setContest(c); cp.setProblem(p); cp.setPoints(pr.points()); cp.setPosition(pos++);
            contestProblems.save(cp);
        }
        return summary(c);
    }

    @Transactional
    public void setPublished(Long id, boolean value) {
        contests.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contest not found.")).setPublished(value);
    }

    private Contest visible(Long id, AuthUser viewer) {
        Contest c = contests.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contest not found."));
        if (!c.isPublished() && !(viewer != null && viewer.isAdmin())) throw new ApiException(HttpStatus.NOT_FOUND, "Contest not found.");
        return c;
    }

    private static ContestSummary summary(Contest c) {
        return new ContestSummary(c.getId(), c.getTitle(), c.getKind(), c.getStartsAt(), c.getEndsAt(), c.getDurationMinutes(), c.isPublished());
    }
}
