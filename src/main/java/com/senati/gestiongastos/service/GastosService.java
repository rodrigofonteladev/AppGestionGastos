package com.senati.gestiongastos.service;

import com.senati.gestiongastos.dto.request.GastoRequestDTO;
import com.senati.gestiongastos.dto.response.GastoConCalculosDTO;
import com.senati.gestiongastos.dto.response.GastoResponseDTO;
import com.senati.gestiongastos.model.Categoria;
import com.senati.gestiongastos.model.Gastos;
import com.senati.gestiongastos.repository.CategoriaRepository;
import com.senati.gestiongastos.repository.GastosRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GastosService implements IGastosService {

    private static final List<String> ESTADOS_VALIDOS = List.of("PENDIENTE", "PAGADO", "ANULADO");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final GastosRepository gastosRepository;
    private final CategoriaRepository categoriaRepository;

    public GastosService(GastosRepository gastosRepository, CategoriaRepository categoriaRepository) {
        this.gastosRepository = gastosRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    @Transactional
    public GastoResponseDTO crear(GastoRequestDTO dto) {
        validarEstado(dto.getEstado());

        Categoria categoria = categoriaRepository.findByIdAndActivoTrue(dto.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoria no encontrada o inactiva con id: " + dto.getCategoriaId()));

        if (tieneComprobante(dto.getNumeroComprobante())) {
            if (gastosRepository.existsByNumeroComprobante(dto.getNumeroComprobante())) {
                throw new RuntimeException("Ya existe un gasto con el comprobante: " + dto.getNumeroComprobante());
            }
        }

        Gastos gasto = new Gastos();
        gasto.setDescripcion(dto.getDescripcion());
        gasto.setMonto(dto.getMonto());
        gasto.setFechaGasto(dto.getFechaGasto());
        gasto.setEstado(dto.getEstado().toUpperCase());
        gasto.setNumeroComprobante(tieneComprobante(dto.getNumeroComprobante()) ? dto.getNumeroComprobante() : null);
        gasto.setCategoria(categoria);

        return convertirAResponseDTO(gastosRepository.save(gasto));
    }

    @Override
    @Transactional
    public GastoResponseDTO actualizarPorId(Long id, GastoRequestDTO dto) {
        validarEstado(dto.getEstado());

        Gastos gasto = gastosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gasto no encontrado con id: " + id));

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoria no encontrada con id: " + dto.getCategoriaId()));

        if (!Boolean.TRUE.equals(categoria.getActivo()) && !gasto.getCategoria().getId().equals(categoria.getId())) {
            throw new RuntimeException("No se puede asignar una categoria inactiva.");
        }

        if (tieneComprobante(dto.getNumeroComprobante())) {
            Optional<Gastos> gastoConComprobante = gastosRepository.findByNumeroComprobante(dto.getNumeroComprobante());
            if (gastoConComprobante.isPresent() && !gastoConComprobante.get().getId().equals(id)) {
                throw new RuntimeException("Ya existe un gasto con el comprobante: " + dto.getNumeroComprobante());
            }
        }

        gasto.setDescripcion(dto.getDescripcion());
        gasto.setMonto(dto.getMonto());
        gasto.setFechaGasto(dto.getFechaGasto());
        gasto.setEstado(dto.getEstado().toUpperCase());
        gasto.setNumeroComprobante(tieneComprobante(dto.getNumeroComprobante()) ? dto.getNumeroComprobante() : null);
        gasto.setCategoria(categoria);

        return convertirAResponseDTO(gastosRepository.save(gasto));
    }

    @Override
    @Transactional
    public GastoResponseDTO actualizarPorComprobante(String numeroComprobante, GastoRequestDTO dto) {
        validarEstado(dto.getEstado());

        Gastos gasto = gastosRepository.findByNumeroComprobante(numeroComprobante)
                .orElseThrow(() -> new RuntimeException("Gasto no encontrado con comprobante: " + numeroComprobante));

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoria no encontrada con id: " + dto.getCategoriaId()));

        if (!Boolean.TRUE.equals(categoria.getActivo()) && !gasto.getCategoria().getId().equals(categoria.getId())) {
            throw new RuntimeException("No se puede asignar una categoria inactiva.");
        }

        gasto.setDescripcion(dto.getDescripcion());
        gasto.setMonto(dto.getMonto());
        gasto.setFechaGasto(dto.getFechaGasto());
        gasto.setEstado(dto.getEstado().toUpperCase());
        gasto.setCategoria(categoria);

        return convertirAResponseDTO(gastosRepository.save(gasto));
    }

    @Override
    public GastoResponseDTO buscarPorComprobante(String numeroComprobante) {
        Gastos gasto = gastosRepository.findByNumeroComprobante(numeroComprobante)
                .orElseThrow(() -> new RuntimeException("Gasto no encontrado con comprobante: " + numeroComprobante));
        return convertirAResponseDTO(gasto);
    }

    @Override
    @Transactional
    public void eliminarPorId(Long id) {
        if (!gastosRepository.existsById(id)) {
            throw new RuntimeException("Gasto no encontrado con id: " + id);
        }
        gastosRepository.deleteById(id);
    }

    @Override
    @Transactional
    public int eliminarPorFecha(LocalDate fechaGasto) {
        int cantidad = gastosRepository.deleteByFechaGasto(fechaGasto);
        if (cantidad == 0) {
            throw new RuntimeException("No se encontraron gastos para la fecha: " + fechaGasto);
        }
        return cantidad;
    }

    @Override
    public List<GastoResponseDTO> listarTodos() {
        return convertirListaAResponseDTO(gastosRepository.findAll());
    }

    @Override
    public GastoResponseDTO buscarPorId(Long id) {
        Gastos gasto = gastosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gasto no encontrado con id: " + id));
        return convertirAResponseDTO(gasto);
    }

    @Override
    public List<GastoResponseDTO> listarOrdenadosPorFecha(String orden) {
        Sort sort = "asc".equalsIgnoreCase(orden)
                ? Sort.by("fechaGasto").ascending()
                : Sort.by("fechaGasto").descending();
        return convertirListaAResponseDTO(gastosRepository.findAll(sort));
    }

    @Override
    public List<GastoResponseDTO> buscarPorDescripcion(String descripcion) {
        return convertirListaAResponseDTO(gastosRepository.findByDescripcionContainingIgnoreCase(descripcion));
    }

    @Override
    public List<GastoResponseDTO> buscarAvanzado(String descripcion, String estado) {
        String desc = (descripcion == null || descripcion.isBlank()) ? null : descripcion.trim();
        String est  = (estado == null || estado.isBlank()) ? null : estado.trim().toUpperCase();
        return convertirListaAResponseDTO(gastosRepository.buscarAvanzado(desc, est));
    }

    @Override
    public GastoConCalculosDTO obtenerDetalle(Long id) {
        Gastos gasto = gastosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gasto no encontrado con id: " + id));

        Long categoriaId = gasto.getCategoria().getId();
        BigDecimal presupuesto = gasto.getCategoria().getPresupuesto();

        BigDecimal totalCategoria = gastosRepository.sumMontoByCategoria(categoriaId);
        if (totalCategoria == null) totalCategoria = BigDecimal.ZERO;
        totalCategoria = totalCategoria.setScale(2, RoundingMode.HALF_UP);

        BigDecimal promedioCategoria = gastosRepository.avgMontoByCategoria(categoriaId);
        if (promedioCategoria == null) promedioCategoria = BigDecimal.ZERO;
        promedioCategoria = promedioCategoria.setScale(2, RoundingMode.HALF_UP);

        BigDecimal porcentajePresupuesto = BigDecimal.ZERO;
        if (presupuesto != null && presupuesto.compareTo(BigDecimal.ZERO) > 0) {
            porcentajePresupuesto = totalCategoria
                    .divide(presupuesto, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        GastoConCalculosDTO dto = new GastoConCalculosDTO();
        dto.setId(gasto.getId());
        dto.setDescripcion(gasto.getDescripcion());
        dto.setMonto(gasto.getMonto());
        dto.setFechaGasto(gasto.getFechaGasto().format(FORMATO_FECHA));
        dto.setEstado(gasto.getEstado());
        dto.setNumeroComprobante(gasto.getNumeroComprobante());
        dto.setCategoria(gasto.getCategoria().getNombre());
        dto.setTotalCategoria(totalCategoria);
        dto.setPromedioCategoria(promedioCategoria);
        dto.setPorcentajePresupuesto(porcentajePresupuesto);

        return dto;
    }

    private List<GastoResponseDTO> convertirListaAResponseDTO(List<Gastos> gastos) {
        Map<Long, BigDecimal> cacheTotales = new HashMap<>();
        return gastos.stream()
                .map(g -> convertirAResponseDTO(g, cacheTotales))
                .collect(Collectors.toList());
    }

    private GastoResponseDTO convertirAResponseDTO(Gastos gasto) {
        return convertirAResponseDTO(gasto, new HashMap<>());
    }

    private GastoResponseDTO convertirAResponseDTO(Gastos gasto, Map<Long, BigDecimal> cacheTotales) {
        GastoResponseDTO dto = new GastoResponseDTO();
        dto.setId(gasto.getId());
        dto.setDescripcion(gasto.getDescripcion());
        dto.setMonto(gasto.getMonto());
        dto.setFechaGasto(gasto.getFechaGasto().format(FORMATO_FECHA));
        dto.setEstado(gasto.getEstado());
        dto.setNumeroComprobante(gasto.getNumeroComprobante());

        Categoria cat = gasto.getCategoria();
        dto.setCategoriaId(cat.getId());
        dto.setCategoria(cat.getNombre());
        dto.setCategoriaActiva(cat.getActivo() == null || cat.getActivo());

        BigDecimal totalCategoria = cacheTotales.computeIfAbsent(cat.getId(), id -> {
            BigDecimal suma = gastosRepository.sumMontoByCategoria(id);
            return suma != null ? suma : BigDecimal.ZERO;
        });

        boolean excede = cat.getPresupuesto() != null
                && totalCategoria.compareTo(cat.getPresupuesto()) > 0;
        dto.setExcedePresupuesto(excede);

        return dto;
    }

    private void validarEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.toUpperCase())) {
            throw new RuntimeException("Estado invalido. Valores permitidos: " + ESTADOS_VALIDOS);
        }
    }

    private boolean tieneComprobante(String numeroComprobante) {
        return numeroComprobante != null && !numeroComprobante.isBlank();
    }
}
