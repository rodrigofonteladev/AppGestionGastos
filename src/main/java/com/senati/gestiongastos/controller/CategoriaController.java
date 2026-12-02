package com.senati.gestiongastos.controller;

import com.senati.gestiongastos.dto.request.CategoriaRequestDTO;
import com.senati.gestiongastos.dto.response.ApiResponse;
import com.senati.gestiongastos.dto.response.CategoriaResponseDTO;
import com.senati.gestiongastos.dto.response.ErrorDetalle;
import com.senati.gestiongastos.service.ICategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final ICategoriaService categoriaService;

    public CategoriaController(ICategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoriaResponseDTO>> crear(@Valid @RequestBody CategoriaRequestDTO dto) {
        try {
            CategoriaResponseDTO respuesta = categoriaService.crear(dto);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("BAD_REQUEST", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaResponseDTO>> actualizar(@PathVariable Long id,
                                                                         @Valid @RequestBody CategoriaRequestDTO dto) {
        try {
            CategoriaResponseDTO respuesta = categoriaService.actualizarPorId(id, dto);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrada")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(ApiResponse.error("BAD_REQUEST", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> eliminar(@PathVariable Long id) {
        try {
            categoriaService.eliminarPorId(id);
            return ResponseEntity.ok(ApiResponse.success("Categoria con ID " + id + " eliminada correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoriaResponseDTO>>> listarTodos() {
        List<CategoriaResponseDTO> lista = categoriaService.listarTodos();
        return ResponseEntity.ok(ApiResponse.success(lista));
    }

    @GetMapping("/inactivas")
    public ResponseEntity<ApiResponse<List<CategoriaResponseDTO>>> listarInactivas() {
        List<CategoriaResponseDTO> lista = categoriaService.listarInactivas();
        return ResponseEntity.ok(ApiResponse.success(lista));
    }

    @PutMapping("/{id}/reactivar")
    public ResponseEntity<ApiResponse<CategoriaResponseDTO>> reactivar(@PathVariable Long id) {
        try {
            CategoriaResponseDTO respuesta = categoriaService.reactivarPorId(id);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoriaResponseDTO>> buscarPorId(@PathVariable Long id) {
        try {
            CategoriaResponseDTO respuesta = categoriaService.buscarPorId(id);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> manejarErroresValidacion(MethodArgumentNotValidException ex) {
        List<ErrorDetalle> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new ErrorDetalle(err.getField(), err.getDefaultMessage()))
                .collect(Collectors.toList());

        ApiResponse<Void> respuesta = ApiResponse.error(
                "VALIDATION_ERROR",
                "Los datos enviados no son válidos.",
                detalles
        );

        return ResponseEntity.badRequest().body(respuesta);
    }
}
