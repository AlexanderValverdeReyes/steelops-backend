package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.RetazoUtil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RetazoUtilRepository extends JpaRepository<RetazoUtil, Long> {

    Optional<RetazoUtil> findByCodigoHijo(String codigoHijo);

    List<RetazoUtil> findByLotePadreId(Long lotePadreId);

    long countByLotePadreId(Long lotePadreId);

    @Query("SELECT COALESCE(SUM(r.longitudRemanenteM), 0.0) FROM RetazoUtil r WHERE r.estado = com.echeverria.steelops.model.enums.EstadoRetazo.DISPONIBLE")
    Double sumMetrosRetazosDisponibles();

    @Query("SELECT COALESCE(SUM(r.pesoEstimadoKg), 0.0) FROM RetazoUtil r")
    Double sumPesoTotalRetazosKg();
}
