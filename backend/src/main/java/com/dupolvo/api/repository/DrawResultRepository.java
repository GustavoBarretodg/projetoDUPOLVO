package com.dupolvo.api.repository;

import com.dupolvo.api.model.DrawResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DrawResultRepository extends JpaRepository<DrawResult, Long> {
    Optional<DrawResult> findByGameTypeAndConcurso(String gameType, Integer concurso);
}
