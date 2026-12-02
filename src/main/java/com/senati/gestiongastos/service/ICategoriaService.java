package com.senati.gestiongastos.service;

import com.senati.gestiongastos.dto.request.CategoriaRequestDTO;
import com.senati.gestiongastos.dto.response.CategoriaResponseDTO;

import java.util.List;

public interface ICategoriaService {

    CategoriaResponseDTO crear(CategoriaRequestDTO dto);

    CategoriaResponseDTO actualizarPorId(Long id, CategoriaRequestDTO dto);

    void eliminarPorId(Long id);

    List<CategoriaResponseDTO> listarTodos();

    List<CategoriaResponseDTO> listarInactivas();

    CategoriaResponseDTO reactivarPorId(Long id);

    CategoriaResponseDTO buscarPorId(Long id);
}
