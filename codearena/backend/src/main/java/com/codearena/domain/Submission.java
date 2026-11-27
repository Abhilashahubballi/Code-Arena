package com.codearena.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "submissions")
@Getter @Setter @NoArgsConstructor
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "problem_id") private Problem problem;
    private Long contestId;
    private String language;
    private String sourceCode;
    @Enumerated(EnumType.STRING) private SubmissionStatus status = SubmissionStatus.QUEUED;
    private int passed;
    private int total;
    private Integer timeMs;
    private Integer memoryKb;
    private String message;
    private int attempts;
    private Instant createdAt = Instant.now();
    private Instant startedAt;
}
