package com.senati.gestiongastos.service;

import com.senati.gestiongastos.dto.request.GastoRequestDTO;
import com.senati.gestiongastos.dto.response.GastoConCalculosDTO;
import com.senati.gestiongastos.dto.response.GastoResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface IGastosService {

    GastoResponseDTO crear(GastoRequestDTO dto);

    GastoResponseDTO actualizarPorId(Long id, GastoRequestDTO dto);

    GastoResponseDTO actualizarPorComprobante(String numeroComprobante, GastoRequestDTO dto);

    GastoResponseDTO buscarPorComprobante(String numeroComprobante);

    void eliminarPorId(Long id);

    int eliminarPorFecha(LocalDate fechaGasto);

    List<GastoResponseDTO> listarTodos();

    GastoResponseDTO buscarPorId(Long id);

    List<GastoResponseDTO> listarOrdenadosPorFecha(String orden);

    List<GastoResponseDTO> buscarPorDescripcion(String descripcion);

    List<GastoResponseDTO> buscarAvanzado(String descripcion, String estado);

    GastoConCalculosDTO obtenerDetalle(Long id);
}
