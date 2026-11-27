package com.codearena.web;

import com.codearena.dto.Dtos.*;
import com.codearena.security.AuthUser;
import com.codearena.service.SubmissionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/submissions")
public class SubmissionController {
    private final SubmissionService service;
    public SubmissionController(SubmissionService service) { this.service = service; }

    @PostMapping public SubmissionDto submit(@AuthenticationPrincipal AuthUser au, @Valid @RequestBody SubmitRequest r) { return service.submit(au, r); }
    @GetMapping("/{id}") public SubmissionDto get(@AuthenticationPrincipal AuthUser au, @PathVariable Long id) { return service.get(au, id); }
    @GetMapping("/mine") public List<SubmissionDto> mine(@AuthenticationPrincipal AuthUser au, @RequestParam(required = false) Long problemId) { return service.mine(au, problemId); }
}
