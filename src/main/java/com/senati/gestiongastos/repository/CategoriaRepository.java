package com.senati.gestiongastos.repository;

import com.senati.gestiongastos.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    Optional<Categoria> findByNombreIgnoreCase(String nombre);

    List<Categoria> findByActivoTrue();

    List<Categoria> findByActivoFalse();

    Optional<Categoria> findByIdAndActivoTrue(Long id);

    Optional<Categoria> findByIdAndActivoFalse(Long id);
}
