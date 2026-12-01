package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.Despacho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DespachoRepository extends JpaRepository<Despacho, Long> {

    Optional<Despacho> findByCodigoVale(String codigoVale);

    List<Despacho> findAllByOrderByFechaDespachoDesc();

    @Query("SELECT COALESCE(SUM(d.pesoTotalKg), 0.0) FROM Despacho d")
    Double sumPesoTotalDespachadoKg();
}
