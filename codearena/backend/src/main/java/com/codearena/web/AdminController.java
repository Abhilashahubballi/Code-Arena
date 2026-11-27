package com.codearena.web;

import com.codearena.dto.Dtos.*;
import com.codearena.security.AuthUser;
import com.codearena.service.ContestService;
import com.codearena.service.ProblemService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin") @PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final ProblemService problems;
    private final ContestService contests;
    public AdminController(ProblemService problems, ContestService contests) { this.problems = problems; this.contests = contests; }

    @GetMapping("/problems") public List<ProblemSummary> problems() { return problems.listAll(); }
    @PostMapping("/problems") public ProblemSummary createProblem(@AuthenticationPrincipal AuthUser au, @Valid @RequestBody ProblemRequest r) { return problems.create(au, r); }
    @PostMapping("/problems/{id}/published") public void publishProblem(@PathVariable Long id, @RequestParam boolean value) { problems.setPublished(id, value); }
    @PostMapping("/contests") public ContestSummary createContest(@AuthenticationPrincipal AuthUser au, @Valid @RequestBody ContestRequest r) { return contests.create(au, r); }
    @PostMapping("/contests/{id}/published") public void publishContest(@PathVariable Long id, @RequestParam boolean value) { contests.setPublished(id, value); }
}
