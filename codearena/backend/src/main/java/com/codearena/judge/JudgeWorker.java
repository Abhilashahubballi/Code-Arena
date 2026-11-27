package com.codearena.judge;

import com.codearena.domain.*;
import com.codearena.repo.*;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Judges one submission: runs every test case in the sandbox, stopping at the first failure.
 * Not transactional on purpose: no DB connection is held while waiting for the sandbox.
 */
@Component
public class JudgeWorker {
    private static final Logger log = LoggerFactory.getLogger(JudgeWorker.class);
    static final int MAX_ATTEMPTS = 3;

    private final SubmissionRepository submissions;
    private final TestCaseRepository testCases;
    private final CodeRunner runner;

    public JudgeWorker(SubmissionRepository submissions, TestCaseRepository testCases, CodeRunner runner) {
        this.submissions = submissions; this.testCases = testCases; this.runner = runner;
    }

    @Async("judgeExecutor")
    public void judge(Long submissionId) {
        try {
            if (submissions.claim(submissionId, Instant.now()) == 0) return; // someone else has it / already done
            Submission s = submissions.findForJudge(submissionId).orElse(null);
            if (s == null) return;
            judgeClaimed(s);
        } catch (Exception e) {
            log.error("Judging failed for submission {}", submissionId, e);
            fail(submissionId, "The judge hit an unexpected error.");
        }
    }

    public void judgeClaimed(Submission s) {
        Languages.Lang lang = Languages.get(s.getLanguage());
        List<TestCase> tests = testCases.findByProblemIdOrderByPositionAsc(s.getProblem().getId());
        s.setTotal(tests.size());
        if (lang == null || tests.isEmpty()) { finish(s, SubmissionStatus.INTERNAL_ERROR, 0, null, null, "This problem can't be judged right now."); return; }

        int passed = 0; Integer maxTime = null, maxMem = null;
        for (int i = 0; i < tests.size(); i++) {
            TestCase t = tests.get(i);
            CodeRunner.Verdict v;
            try {
                v = runner.run(new CodeRunner.RunRequest(lang.judge0Id(), s.getSourceCode(), t.getInput(),
                        t.getExpectedOutput(), s.getProblem().getTimeLimitMs(), s.getProblem().getMemoryLimitKb()));
            } catch (CodeRunner.UnavailableException e) {
                retryOrFail(s, e);
                return;
            }
            if (v.timeMs() != null) maxTime = maxTime == null ? v.timeMs() : Math.max(maxTime, v.timeMs());
            if (v.memoryKb() != null) maxMem = maxMem == null ? v.memoryKb() : Math.max(maxMem, v.memoryKb());
            if (v.outcome() == CodeRunner.Outcome.PASSED) { passed++; continue; }

            SubmissionStatus st = switch (v.outcome()) {
                case WRONG_ANSWER -> SubmissionStatus.WRONG_ANSWER;
                case TIME_LIMIT -> SubmissionStatus.TIME_LIMIT;
                case COMPILE_ERROR -> SubmissionStatus.COMPILE_ERROR;
                case RUNTIME_ERROR -> SubmissionStatus.RUNTIME_ERROR;
                default -> SubmissionStatus.INTERNAL_ERROR;
            };
            finish(s, st, passed, maxTime, maxMem, explain(v, t, i + 1));
            return;
        }
        finish(s, SubmissionStatus.ACCEPTED, passed, maxTime, maxMem, null);
    }

    /** Hidden tests never leak their data; only sample tests show input/expected/actual. */
    static String explain(CodeRunner.Verdict v, TestCase t, int n) {
        String where = t.isSample() ? "Sample test " + n : "Hidden test " + n;
        return switch (v.outcome()) {
            case COMPILE_ERROR -> cut(v.compileOutput(), 3000);
            case TIME_LIMIT -> where + ": time limit exceeded.";
            case RUNTIME_ERROR -> where + ": runtime error.\n" + cut(v.stderr(), 1500);
            case WRONG_ANSWER -> t.isSample()
                    ? where + ": wrong answer.\nInput:\n" + cut(t.getInput(), 500) + "\nExpected:\n" + cut(t.getExpectedOutput(), 500)
                      + "\nYour output:\n" + cut(v.stdout(), 500)
                    : where + ": wrong answer.";
            default -> "The judge hit an internal error.";
        };
    }

    private void retryOrFail(Submission s, Exception cause) {
        log.warn("Sandbox unavailable for submission {} (attempt {}): {}", s.getId(), s.getAttempts() + 1, cause.getMessage());
        s.setAttempts(s.getAttempts() + 1);
        if (s.getAttempts() < MAX_ATTEMPTS) { s.setStatus(SubmissionStatus.QUEUED); s.setStartedAt(null); submissions.save(s); }
        else finish(s, SubmissionStatus.INTERNAL_ERROR, 0, null, null, "The code runner is unavailable. Try submitting again in a few minutes.");
    }

    private void finish(Submission s, SubmissionStatus st, int passed, Integer ms, Integer kb, String msg) {
        s.setStatus(st); s.setPassed(passed); s.setTimeMs(ms); s.setMemoryKb(kb); s.setMessage(msg);
        submissions.save(s);
    }

    private void fail(Long id, String msg) {
        submissions.findById(id).ifPresent(s -> finish(s, SubmissionStatus.INTERNAL_ERROR, s.getPassed(), null, null, msg));
    }

    private static String cut(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max) + "\n…(truncated)";
    }
}
