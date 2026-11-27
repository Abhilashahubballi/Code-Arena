package com.codearena.web;

import com.codearena.domain.Difficulty;
import com.codearena.dto.Dtos.*;
import com.codearena.judge.Languages;
import com.codearena.security.AuthUser;
import com.codearena.service.ProblemService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class ProblemController {
    private final ProblemService problems;
    public ProblemController(ProblemService problems) { this.problems = problems; }

    @GetMapping("/languages")
    public List<LanguageDto> languages() {
        List<LanguageDto> out = new ArrayList<>();
        Languages.all().forEach(l -> out.add(new LanguageDto(l.key(), l.label())));
        return out;
    }

    @GetMapping("/problems")
    public List<ProblemSummary> list(@RequestParam(required = false) Difficulty difficulty, @AuthenticationPrincipal AuthUser au) {
        return problems.list(au, difficulty);
    }

    @GetMapping("/problems/{slug}")
    public ProblemDetail get(@PathVariable String slug, @AuthenticationPrincipal AuthUser au) { return problems.get(slug, au); }
}
