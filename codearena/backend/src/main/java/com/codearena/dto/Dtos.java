package com.codearena.dto;

import com.codearena.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(@NotBlank @Size(max = 100) String name, @NotBlank @Email @Size(max = 190) String email,
                                  @NotBlank @Size(min = 8, max = 72) String password) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record UserDto(Long id, String name, String email, Role role) {}
    public record AuthResponse(String token, UserDto user) {}

    public record LanguageDto(String key, String label) {}

    public record ProblemSummary(Long id, String slug, String title, Difficulty difficulty, boolean published, boolean solved) {}
    public record SampleDto(String input, String expectedOutput) {}
    public record ProblemDetail(Long id, String slug, String title, String statement, Difficulty difficulty,
                                int timeLimitMs, int memoryLimitKb, boolean published, List<SampleDto> samples) {}
    public record TestCaseRequest(@NotNull @Size(max = 1_000_000) String input, @NotNull @Size(max = 1_000_000) String expectedOutput, boolean sample) {}
    public record ProblemRequest(@NotBlank @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*") @Size(max = 80) String slug,
                                 @NotBlank @Size(max = 200) String title, @NotBlank @Size(max = 50_000) String statement,
                                 @NotNull Difficulty difficulty,
                                 @Min(100) @Max(10_000) int timeLimitMs, @Min(16_384) @Max(512_000) int memoryLimitKb,
                                 boolean published, @NotEmpty @Size(max = 100) @Valid List<TestCaseRequest> tests) {}

    public record SubmitRequest(@NotNull Long problemId, Long contestId, @NotBlank String language,
                                @NotBlank @Size(max = 65_536) String sourceCode) {}
    public record SubmissionDto(Long id, Long problemId, String problemSlug, String problemTitle, Long contestId, String language,
                                SubmissionStatus status, int passed, int total, Integer timeMs, Integer memoryKb,
                                String message, Instant createdAt, String sourceCode) {}

    public record ContestSummary(Long id, String title, ContestKind kind, Instant startsAt, Instant endsAt,
                                 Integer durationMinutes, boolean published) {}
    public record ContestProblemDto(Long problemId, String slug, String title, Difficulty difficulty, int points) {}
    public record ContestDetail(ContestSummary summary, String description, boolean joined, Instant deadline,
                                Instant serverTime, List<ContestProblemDto> problems) {}
    public record ContestProblemRequest(@NotNull Long problemId, @Min(1) @Max(10_000) int points) {}
    public record ContestRequest(@NotBlank @Size(max = 200) String title, @Size(max = 4000) String description,
                                 @NotNull ContestKind kind, @NotNull Instant startsAt, @NotNull Instant endsAt,
                                 @Min(1) @Max(1440) Integer durationMinutes, boolean published,
                                 @NotEmpty @Valid List<ContestProblemRequest> problems) {}
    public record LeaderRow(int rank, Long userId, String name, int score, int solved, int penaltyMinutes) {}
}
