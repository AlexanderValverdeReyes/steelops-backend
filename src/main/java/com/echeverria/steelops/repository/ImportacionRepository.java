package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.Importacion;
import com.echeverria.steelops.model.enums.EstadoAduanero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImportacionRepository extends JpaRepository<Importacion, Long> {

    Optional<Importacion> findByCodigoImp(String codigoImp);

    List<Importacion> findByEstadoAduanero(EstadoAduanero estadoAduanero);

    @Query("SELECT COALESCE(SUM(i.toneladas), 0.0) FROM Importacion i WHERE i.estadoAduanero = :estado")
    Double sumToneladasByEstado(@Param("estado") EstadoAduanero estado);

    @Query("SELECT COALESCE(SUM(i.toneladas), 0.0) FROM Importacion i WHERE i.estadoAduanero = com.echeverria.steelops.model.enums.EstadoAduanero.ADUANA_AGENTE AND i.diasEnPuerto > :umbral")
    Double sumToneladasEnRiesgoAduana(@Param("umbral") Integer umbral);

    @Query("SELECT COALESCE(AVG(i.diasEnPuerto), 0.0) FROM Importacion i WHERE i.estadoAduanero <> com.echeverria.steelops.model.enums.EstadoAduanero.TRANSITO_MARITIMO")
    Double avgDiasEnPuerto();

    @Query("SELECT i FROM Importacion i WHERE i.estadoAduanero = com.echeverria.steelops.model.enums.EstadoAduanero.ADUANA_AGENTE AND i.diasEnPuerto > :umbral ORDER BY i.diasEnPuerto DESC")
    List<Importacion> findAlertasAduanaSuperanUmbral(@Param("umbral") Integer umbral);
}
