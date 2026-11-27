package com.codearena.domain;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "contests")
@Getter @Setter @NoArgsConstructor
public class Contest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String title;
    private String description;
    @Enumerated(EnumType.STRING) private ContestKind kind;
    private Instant startsAt;
    private Instant endsAt;
    private Integer durationMinutes;
    private boolean published;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by") private User createdBy;
    private Instant createdAt = Instant.now();

    /** Assessments give each candidate their own timer from the moment they start, capped by the window end. */
    public Instant deadlineFor(Participation p) {
        if (kind == ContestKind.ASSESSMENT && durationMinutes != null) {
            Instant personal = p.getStartedAt().plus(Duration.ofMinutes(durationMinutes));
            return personal.isBefore(endsAt) ? personal : endsAt;
        }
        return endsAt;
    }
}
