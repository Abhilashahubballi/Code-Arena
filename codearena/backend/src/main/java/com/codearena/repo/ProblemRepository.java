package com.codearena.repo;

import com.codearena.domain.Problem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<Problem, Long> {
    Optional<Problem> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Problem> findByPublishedTrueOrderByIdAsc();
    List<Problem> findAllByOrderByIdDesc();
}
