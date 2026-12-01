package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.InspeccionQaQc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InspeccionQaQcRepository extends JpaRepository<InspeccionQaQc, Long> {
    Optional<InspeccionQaQc> findByLoteId(Long loteId);
}
