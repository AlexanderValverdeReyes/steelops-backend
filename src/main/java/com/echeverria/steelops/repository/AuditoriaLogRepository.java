package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.AuditoriaLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditoriaLogRepository extends JpaRepository<AuditoriaLog, Long> {
    List<AuditoriaLog> findTop5ByOrderByFechaHoraDesc();
    List<AuditoriaLog> findAllByOrderByFechaHoraDesc();
}
