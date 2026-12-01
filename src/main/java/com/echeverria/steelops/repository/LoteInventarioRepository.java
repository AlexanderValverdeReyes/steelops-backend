package com.echeverria.steelops.repository;

import com.echeverria.steelops.model.LoteInventario;
import com.echeverria.steelops.model.enums.EstadoQa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoteInventarioRepository extends JpaRepository<LoteInventario, Long> {

    Optional<LoteInventario> findByCodigoLote(String codigoLote);

    List<LoteInventario> findByEstadoQa(EstadoQa estadoQa);

    @Query("SELECT COALESCE(SUM(l.pesoDisponibleKg), 0.0) FROM LoteInventario l WHERE l.estadoQa = com.echeverria.steelops.model.enums.EstadoQa.LIBERADO")
    Double sumStockLiberadoKg();

    @Query("SELECT COALESCE(SUM(l.pesoInicialKg - l.pesoDisponibleKg), 0.0) FROM LoteInventario l WHERE l.estadoQa = com.echeverria.steelops.model.enums.EstadoQa.LIBERADO")
    Double sumPesoConsumidoKg();

    @Query("SELECT COUNT(l) FROM LoteInventario l WHERE l.estadoQa = :estado")
    Long countByEstadoQa(@Param("estado") EstadoQa estado);

    @Query("SELECT l FROM LoteInventario l WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(l.codigoLote) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(l.tipoPerfil) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(l.coladaHeatNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(l.normaAstm) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:ubicacion IS NULL OR :ubicacion = '' OR LOWER(l.ubicacionPatio) = LOWER(:ubicacion)) " +
           "AND (:estadoQa IS NULL OR l.estadoQa = :estadoQa) " +
           "ORDER BY l.codigoLote ASC")
    List<LoteInventario> buscarConFiltros(@Param("search") String search,
                                          @Param("ubicacion") String ubicacion,
                                          @Param("estadoQa") EstadoQa estadoQa);
}
