package com.codearena.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "problems")
@Getter @Setter @NoArgsConstructor
public class Problem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String slug;
    private String title;
    private String statement;
    @Enumerated(EnumType.STRING) private Difficulty difficulty;
    private int timeLimitMs;
    private int memoryLimitKb;
    private boolean published;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by") private User createdBy;
    private Instant createdAt = Instant.now();
}
