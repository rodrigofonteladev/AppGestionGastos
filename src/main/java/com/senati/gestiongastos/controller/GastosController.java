package com.senati.gestiongastos.controller;

import com.senati.gestiongastos.dto.request.GastoRequestDTO;
import com.senati.gestiongastos.dto.response.*;
import com.senati.gestiongastos.service.IGastosService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/gastos")
public class GastosController {

    private final IGastosService gastosService;

    public GastosController(IGastosService gastosService) {
        this.gastosService = gastosService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GastoResponseDTO>> crear(@Valid @RequestBody GastoRequestDTO dto) {
        try {
            GastoResponseDTO respuesta = gastosService.crear(dto);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("BAD_REQUEST", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GastoResponseDTO>> actualizarPorId(@PathVariable Long id,
                                                                         @Valid @RequestBody GastoRequestDTO dto) {
        try {
            GastoResponseDTO respuesta = gastosService.actualizarPorId(id, dto);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(ApiResponse.error("BAD_REQUEST", e.getMessage()));
        }
    }

    @GetMapping("/comprobante/{numeroComprobante}")
    public ResponseEntity<ApiResponse<GastoResponseDTO>> buscarPorComprobante(@PathVariable String numeroComprobante) {
        try {
            GastoResponseDTO respuesta = gastosService.buscarPorComprobante(numeroComprobante);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }

    @PutMapping("/comprobante/{numeroComprobante}")
    public ResponseEntity<ApiResponse<GastoResponseDTO>> actualizarPorComprobante(@PathVariable String numeroComprobante,
                                                                                  @Valid @RequestBody GastoRequestDTO dto) {
        try {
            GastoResponseDTO respuesta = gastosService.actualizarPorComprobante(numeroComprobante, dto);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(ApiResponse.error("BAD_REQUEST", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> eliminarPorId(@PathVariable Long id) {
        try {
            gastosService.eliminarPorId(id);
            return ResponseEntity.ok(ApiResponse.success("Gasto con ID " + id + " eliminado correctamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }

    @DeleteMapping("/fecha/{fechaGasto}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> eliminarPorFecha(@PathVariable String fechaGasto) {
        try {
            LocalDate fecha = LocalDate.parse(fechaGasto);
            int eliminados = gastosService.eliminarPorFecha(fecha);
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("mensaje", "Gastos eliminados exitosamente");
            respuesta.put("cantidadEliminada", eliminados);
            respuesta.put("fecha", fechaGasto);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("INVALID_DATE_FORMAT", "Formato de fecha invalido. Use: yyyy-MM-dd"));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("No se encontraron")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
            }
            return ResponseEntity.badRequest().body(ApiResponse.error("BAD_REQUEST", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GastoResponseDTO>> buscarPorId(@PathVariable Long id) {
        try {
            GastoResponseDTO respuesta = gastosService.buscarPorId(id);
            return ResponseEntity.ok(ApiResponse.success(respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("NOT_FOUND", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<GastoResponseDTO>>> listarTodos() {
        List<GastoResponseDTO> lista = gastosService.listarTodos();
        return ResponseEntity.ok(ApiResponse.success(lista));
    }

    @GetMapping("/ordenados")
    public ResponseEntity<ApiResponse<List<GastoResponseDTO>>> listarOrdenados(
            @RequestParam(defaultValue = "desc") String orden) {
        List<GastoResponseDTO> lista = gastosService.listarOrdenadosPorFecha(orden);
        return ResponseEntity.ok(ApiResponse.success(lista));
    }

    @GetMapping("/buscar")
    public ResponseEntity<ApiResponse<List<GastoResponseDTO>>> buscarPorDescripcion(@RequestParam String descripcion) {
        if (descripcion.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("BAD_REQUEST", "La descripcion de busqueda es obligatoria."));
        }
        List<GastoResponseDTO> lista = gastosService.buscarPorDescripcion(descripcion);
        return ResponseEntity.ok(ApiResponse.success(lista));
    }

    @GetMapping("/buscar/avanzado")
    public ResponseEntity<ApiResponse<List<GastoResponseDTO>>> buscarAvanzado(
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) String estado) {
        List<GastoResponseDTO> lista = gastosService.buscarAvanzado(descripcion, estado);
        return ResponseEntity.ok(ApiResponse.success(lista));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<ApiResponse<GastoConCalculosDTO>> obtenerDetalle(@PathVariable Long id) {
        try {
            GastoConCalculosDTO respuesta = gastosService.obtenerDetalle(id);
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
