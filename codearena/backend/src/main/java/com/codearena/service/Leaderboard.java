package com.codearena.service;

import com.codearena.dto.Dtos.LeaderRow;
import com.codearena.domain.SubmissionStatus;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

/** ICPC-style ranking: most points first, then least penalty (minutes to each solve + 10 per wrong attempt). */
public final class Leaderboard {
    private Leaderboard() {}
    public static final int WRONG_PENALTY_MINUTES = 10;

    public record Entry(Long userId, String name, Long problemId, SubmissionStatus status, Instant at) {}

    /** entries must be in chronological order and contain only final verdicts (no compile errors / internal errors). */
    public static List<LeaderRow> compute(List<Entry> entries, Map<Long, Integer> pointsByProblem, Map<Long, Instant> startByUser) {
        record Key(Long user, Long problem) {}
        Map<Key, Integer> wrong = new HashMap<>();
        Set<Key> solvedKeys = new HashSet<>();
        Map<Long, String> names = new HashMap<>();
        Map<Long, int[]> totals = new LinkedHashMap<>(); // [score, solved, penalty]

        for (Entry e : entries) {
            if (!pointsByProblem.containsKey(e.problemId())) continue;
            names.put(e.userId(), e.name());
            totals.computeIfAbsent(e.userId(), k -> new int[3]);
            Key k = new Key(e.userId(), e.problemId());
            if (solvedKeys.contains(k)) continue;
            if (e.status() == SubmissionStatus.ACCEPTED) {
                solvedKeys.add(k);
                int[] t = totals.get(e.userId());
                Instant start = startByUser.getOrDefault(e.userId(), e.at());
                long minutes = Math.max(0, Duration.between(start, e.at()).toMinutes());
                t[0] += pointsByProblem.get(e.problemId());
                t[1] += 1;
                t[2] += (int) minutes + WRONG_PENALTY_MINUTES * wrong.getOrDefault(k, 0);
            } else {
                wrong.merge(k, 1, Integer::sum);
            }
        }
        List<Map.Entry<Long, int[]>> sorted = new ArrayList<>(totals.entrySet());
        sorted.sort((a, b) -> a.getValue()[0] != b.getValue()[0] ? Integer.compare(b.getValue()[0], a.getValue()[0])
                : Integer.compare(a.getValue()[2], b.getValue()[2]));
        List<LeaderRow> rows = new ArrayList<>();
        int rank = 0; int[] prev = null;
        for (int i = 0; i < sorted.size(); i++) {
            int[] v = sorted.get(i).getValue();
            if (prev == null || v[0] != prev[0] || v[2] != prev[2]) rank = i + 1;
            prev = v;
            Long uid = sorted.get(i).getKey();
            rows.add(new LeaderRow(rank, uid, names.get(uid), v[0], v[1], v[2]));
        }
        return rows;
    }
}
