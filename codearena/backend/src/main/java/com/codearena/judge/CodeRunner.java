package com.codearena.judge;

public interface CodeRunner {
    enum Outcome { PASSED, WRONG_ANSWER, TIME_LIMIT, RUNTIME_ERROR, COMPILE_ERROR, INTERNAL_ERROR }
    record RunRequest(int languageId, String source, String stdin, String expected, int timeLimitMs, int memoryLimitKb) {}
    record Verdict(Outcome outcome, String stdout, String stderr, String compileOutput, Integer timeMs, Integer memoryKb) {}

    /** Thrown when the sandbox can't be reached; the submission is retried rather than failed. */
    class UnavailableException extends RuntimeException {
        public UnavailableException(String m, Throwable cause) { super(m, cause); }
    }

    Verdict run(RunRequest request);
}
