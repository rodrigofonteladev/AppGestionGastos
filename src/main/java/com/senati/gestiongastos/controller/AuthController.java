package com.senati.gestiongastos.controller;

import com.senati.gestiongastos.dto.request.AuthRequestDTO;
import com.senati.gestiongastos.dto.response.ApiResponse;
import com.senati.gestiongastos.dto.response.AuthResponseDTO;
import com.senati.gestiongastos.dto.response.ErrorDetalle;
import com.senati.gestiongastos.model.Usuario;
import com.senati.gestiongastos.repository.UsuarioRepository;
import com.senati.gestiongastos.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> registrar(@Valid @RequestBody AuthRequestDTO request) {
        if (usuarioRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("CONFLICT", "El usuario ya existe"));
        }

        Usuario usuario = new Usuario(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                "ROLE_USER"
        );

        usuarioRepository.save(usuario);
        String token = jwtService.generarToken(usuario);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(new AuthResponseDTO(token)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(@Valid @RequestBody AuthRequestDTO request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("UNAUTHORIZED", "Usuario o contraseña incorrectos"));
        }

        Usuario usuario = usuarioRepository.findByUsername(request.getUsername()).orElseThrow();
        String token = jwtService.generarToken(usuario);

        return ResponseEntity.ok(ApiResponse.success(new AuthResponseDTO(token)));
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
