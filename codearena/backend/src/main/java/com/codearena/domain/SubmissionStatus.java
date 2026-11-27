package com.codearena.domain;

public enum SubmissionStatus {
    QUEUED, RUNNING, ACCEPTED, WRONG_ANSWER, TIME_LIMIT, RUNTIME_ERROR, COMPILE_ERROR, INTERNAL_ERROR;
    public boolean isFinal() { return this != QUEUED && this != RUNNING; }
}
