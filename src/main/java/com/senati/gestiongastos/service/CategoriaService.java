package com.senati.gestiongastos.service;

import com.senati.gestiongastos.dto.request.CategoriaRequestDTO;
import com.senati.gestiongastos.dto.response.CategoriaResponseDTO;
import com.senati.gestiongastos.model.Categoria;
import com.senati.gestiongastos.repository.CategoriaRepository;
import com.senati.gestiongastos.repository.GastosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CategoriaService implements ICategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final GastosRepository gastosRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, GastosRepository gastosRepository) {
        this.categoriaRepository = categoriaRepository;
        this.gastosRepository = gastosRepository;
    }

    @Override
    @Transactional
    public CategoriaResponseDTO crear(CategoriaRequestDTO dto) {
        Optional<Categoria> existente = categoriaRepository.findByNombreIgnoreCase(dto.getNombre());
        if (existente.isPresent()) {
            Categoria catExistente = existente.get();
            if (Boolean.TRUE.equals(catExistente.getActivo())) {
                throw new RuntimeException("Ya existe una categoria con el nombre: " + dto.getNombre());
            }
            catExistente.setNombre(dto.getNombre());
            catExistente.setDescripcion(dto.getDescripcion());
            catExistente.setPresupuesto(dto.getPresupuesto());
            catExistente.setActivo(true);
            return convertirAResponseDTO(categoriaRepository.save(catExistente));
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());
        categoria.setPresupuesto(dto.getPresupuesto());
        categoria.setActivo(true);

        return convertirAResponseDTO(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public CategoriaResponseDTO actualizarPorId(Long id, CategoriaRequestDTO dto) {
        Categoria categoria = categoriaRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Categoria no encontrada con id: " + id));

        Optional<Categoria> existing = categoriaRepository.findByNombreIgnoreCase(dto.getNombre());
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new RuntimeException("Ya existe una categoria con el nombre: " + dto.getNombre());
        }

        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());
        categoria.setPresupuesto(dto.getPresupuesto());

        return convertirAResponseDTO(categoriaRepository.save(categoria));
    }

    @Override
    @Transactional
    public void eliminarPorId(Long id) {
        Categoria categoria = categoriaRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Categoria no encontrada con id: " + id));
        categoria.setActivo(false);
        categoriaRepository.save(categoria);
    }

    @Override
    public List<CategoriaResponseDTO> listarTodos() {
        return categoriaRepository.findByActivoTrue().stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoriaResponseDTO> listarInactivas() {
        return categoriaRepository.findByActivoFalse().stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoriaResponseDTO reactivarPorId(Long id) {
        Categoria categoria = categoriaRepository.findByIdAndActivoFalse(id)
                .orElseThrow(() -> new RuntimeException("Categoria inactiva no encontrada con id: " + id));
        categoria.setActivo(true);
        return convertirAResponseDTO(categoriaRepository.save(categoria));
    }

    @Override
    public CategoriaResponseDTO buscarPorId(Long id) {
        Categoria categoria = categoriaRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RuntimeException("Categoria no encontrada con id: " + id));
        return convertirAResponseDTO(categoria);
    }

    private CategoriaResponseDTO convertirAResponseDTO(Categoria categoria) {
        CategoriaResponseDTO dto = new CategoriaResponseDTO();
        dto.setId(categoria.getId());
        dto.setNombre(categoria.getNombre());
        dto.setDescripcion(categoria.getDescripcion());
        dto.setPresupuesto(categoria.getPresupuesto());

        BigDecimal totalGastado = gastosRepository.sumMontoByCategoria(categoria.getId());
        dto.setTotalGastado(totalGastado != null
                ? totalGastado.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);

        Long cantidadGastos = gastosRepository.countByCategoria(categoria.getId());
        dto.setCantidadGastos(cantidadGastos != null ? cantidadGastos.intValue() : 0);

        return dto;
    }
}
