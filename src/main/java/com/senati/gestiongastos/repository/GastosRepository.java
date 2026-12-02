package com.senati.gestiongastos.repository;

import com.senati.gestiongastos.model.Gastos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface GastosRepository extends JpaRepository<Gastos, Long> {

    Optional<Gastos> findByNumeroComprobante(String numeroComprobante);

    boolean existsByNumeroComprobante(String numeroComprobante);

    List<Gastos> findByFechaGasto(LocalDate fechaGasto);

    List<Gastos> findByDescripcionContainingIgnoreCase(String descripcion);

    @Query("SELECT g FROM Gastos g WHERE " +
           "(:descripcion IS NULL OR LOWER(g.descripcion) LIKE LOWER(CONCAT('%', :descripcion, '%'))) AND " +
           "(:estado IS NULL OR g.estado = :estado)")
    List<Gastos> buscarAvanzado(@Param("descripcion") String descripcion,
                                @Param("estado") String estado);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM Gastos g WHERE g.fechaGasto = :fechaGasto")
    int deleteByFechaGasto(@Param("fechaGasto") LocalDate fechaGasto);

    @Query("SELECT SUM(g.monto) FROM Gastos g WHERE g.categoria.id = :categoriaId")
    BigDecimal sumMontoByCategoria(@Param("categoriaId") Long categoriaId);

    @Query("SELECT AVG(g.monto) FROM Gastos g WHERE g.categoria.id = :categoriaId")
    BigDecimal avgMontoByCategoria(@Param("categoriaId") Long categoriaId);

    @Query("SELECT COUNT(g) FROM Gastos g WHERE g.categoria.id = :categoriaId")
    Long countByCategoria(@Param("categoriaId") Long categoriaId);
}
