package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo, Long> {
    Optional<OrdenTrabajo> findByCodigoOt(String codigoOt);
    List<OrdenTrabajo> findByEstado(String estado);
}
