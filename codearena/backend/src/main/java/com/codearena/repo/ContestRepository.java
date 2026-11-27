package com.codearena.repo;

import com.codearena.domain.Contest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContestRepository extends JpaRepository<Contest, Long> {
    List<Contest> findByPublishedTrueOrderByStartsAtDesc();
    List<Contest> findAllByOrderByStartsAtDesc();
}
