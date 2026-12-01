package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.RegistroCorte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistroCorteRepository extends JpaRepository<RegistroCorte, Long> {

    @Query("SELECT COALESCE(SUM(c.scrapGeneradoKg), 0.0) FROM RegistroCorte c")
    Double sumScrapAcumuladoKg();

    List<RegistroCorte> findAllByOrderByFechaCorteDesc();
}
