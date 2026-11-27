package com.codearena.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.codearena.domain.*;
import com.codearena.dto.Dtos.LeaderRow;
import com.codearena.judge.CodeRunner;
import com.codearena.judge.JudgeWorker;
import com.codearena.repo.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JudgeAndLeaderboardTest {
    SubmissionRepository subs = mock(SubmissionRepository.class);
    TestCaseRepository tcs = mock(TestCaseRepository.class);
    CodeRunner runner = mock(CodeRunner.class);
    JudgeWorker worker = new JudgeWorker(subs, tcs, runner);
    Submission s;

    static TestCase tc(boolean sample, int pos) {
        TestCase t = new TestCase(); t.setInput("in" + pos); t.setExpectedOutput("out" + pos); t.setSample(sample); t.setPosition(pos); return t;
    }
    static CodeRunner.Verdict v(CodeRunner.Outcome o) { return new CodeRunner.Verdict(o, "got", "", "", 12, 2048); }

    @BeforeEach
    void setup() {
        Problem p = new Problem(); p.setId(1L); p.setTimeLimitMs(1000); p.setMemoryLimitKb(65536);
        s = new Submission(); s.setId(9L); s.setProblem(p); s.setLanguage("python"); s.setSourceCode("print(1)");
        when(tcs.findByProblemIdOrderByPositionAsc(1L)).thenReturn(List.of(tc(true, 0), tc(false, 1), tc(false, 2)));
    }

    @Test
    void acceptedWhenAllPass() {
        when(runner.run(any())).thenReturn(v(CodeRunner.Outcome.PASSED));
        worker.judgeClaimed(s);
        assertEquals(SubmissionStatus.ACCEPTED, s.getStatus());
        assertEquals(3, s.getPassed());
        assertEquals(12, s.getTimeMs());
    }

    @Test
    void stopsAtFirstFailureAndHidesHiddenTestData() {
        when(runner.run(any())).thenReturn(v(CodeRunner.Outcome.PASSED), v(CodeRunner.Outcome.WRONG_ANSWER));
        worker.judgeClaimed(s);
        assertEquals(SubmissionStatus.WRONG_ANSWER, s.getStatus());
        assertEquals(1, s.getPassed());
        assertEquals(3, s.getTotal());
        assertTrue(s.getMessage().startsWith("Hidden test 2"));
        assertFalse(s.getMessage().contains("out1"), "hidden expected output must not leak");
        verify(runner, times(2)).run(any());
    }

    @Test
    void requeuesWhenSandboxDown_thenFailsAfterMaxAttempts() {
        when(runner.run(any())).thenThrow(new CodeRunner.UnavailableException("down", null));
        worker.judgeClaimed(s);
        assertEquals(SubmissionStatus.QUEUED, s.getStatus());
        worker.judgeClaimed(s); worker.judgeClaimed(s);
        assertEquals(SubmissionStatus.INTERNAL_ERROR, s.getStatus());
    }

    @Test
    void leaderboardRanksByPointsThenPenalty() {
        Instant t0 = Instant.parse("2026-01-01T10:00:00Z");
        var e = List.of(
            new Leaderboard.Entry(1L, "Asha", 100L, SubmissionStatus.WRONG_ANSWER, t0.plusSeconds(5 * 60)),
            new Leaderboard.Entry(1L, "Asha", 100L, SubmissionStatus.ACCEPTED, t0.plusSeconds(20 * 60)),
            new Leaderboard.Entry(2L, "Ben", 100L, SubmissionStatus.ACCEPTED, t0.plusSeconds(30 * 60)),
            new Leaderboard.Entry(2L, "Ben", 200L, SubmissionStatus.ACCEPTED, t0.plusSeconds(40 * 60)),
            new Leaderboard.Entry(3L, "Chen", 100L, SubmissionStatus.ACCEPTED, t0.plusSeconds(10 * 60)));
        List<LeaderRow> rows = Leaderboard.compute(e, Map.of(100L, 100, 200L, 100), Map.of(1L, t0, 2L, t0, 3L, t0));
        assertEquals("Ben", rows.get(0).name());          // 200 pts
        assertEquals(2, rows.get(0).solved());
        assertEquals("Chen", rows.get(1).name());          // 100 pts, 10 min
        assertEquals("Asha", rows.get(2).name());          // 100 pts, 20 + 10 penalty
        assertEquals(30, rows.get(2).penaltyMinutes());
    }
}
