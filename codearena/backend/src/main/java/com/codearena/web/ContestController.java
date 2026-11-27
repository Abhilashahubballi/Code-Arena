package com.codearena.web;

import com.codearena.dto.Dtos.*;
import com.codearena.security.AuthUser;
import com.codearena.service.ContestService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/contests")
public class ContestController {
    private final ContestService contests;
    public ContestController(ContestService contests) { this.contests = contests; }

    @GetMapping public List<ContestSummary> list(@AuthenticationPrincipal AuthUser au) { return contests.list(au); }
    @GetMapping("/{id}") public ContestDetail get(@PathVariable Long id, @AuthenticationPrincipal AuthUser au) { return contests.get(id, au); }
    @PostMapping("/{id}/join") public ContestDetail join(@PathVariable Long id, @AuthenticationPrincipal AuthUser au) { return contests.join(au, id); }
    @GetMapping("/{id}/leaderboard") public List<LeaderRow> leaderboard(@PathVariable Long id, @AuthenticationPrincipal AuthUser au) { return contests.leaderboard(id, au); }
}
