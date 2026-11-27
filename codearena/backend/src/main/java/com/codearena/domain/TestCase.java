package com.codearena.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "test_cases")
@Getter @Setter @NoArgsConstructor
public class TestCase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "problem_id") private Problem problem;
    private String input;
    private String expectedOutput;
    @Column(name = "is_sample") private boolean sample;
    private int position;
}
