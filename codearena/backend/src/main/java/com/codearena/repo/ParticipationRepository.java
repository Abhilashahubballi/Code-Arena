package com.codearena.repo;

import com.codearena.domain.Participation;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    Optional<Participation> findByContestIdAndUserId(Long contestId, Long userId);
    List<Participation> findByContestId(Long contestId);
}
