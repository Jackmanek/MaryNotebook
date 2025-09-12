package com.marynotebook.MaryNotebook.controller;

import com.marynotebook.MaryNotebook.dto.RecuerdoDTO;
import com.marynotebook.MaryNotebook.dto.request.ActualizarRecuerdoRequest;
import com.marynotebook.MaryNotebook.dto.request.CrearRecuerdoRequest;
import com.marynotebook.MaryNotebook.dto.response.ApiResponse;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.UserRepository;
import com.marynotebook.MaryNotebook.security.jwt.JwtUtils;
import com.marynotebook.MaryNotebook.service.RecuerdoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/recuerdos")
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class RecuerdoController {

    @Autowired
    private UserRepository userRepository;
    private final RecuerdoService recuerdoService;
    private final JwtUtils jwtUtils; // Para obtener usuario del token

    public RecuerdoController(RecuerdoService recuerdoService, JwtUtils jwtUtils) {
        this.recuerdoService = recuerdoService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Obtener el último recuerdo (página principal)
     */
    @GetMapping("/ultimo")
    public ResponseEntity<ApiResponse<RecuerdoDTO>> obtenerUltimoRecuerdo(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            Optional<RecuerdoDTO> ultimoRecuerdo = recuerdoService.obtenerUltimoRecuerdo(usuarioId);

            if (ultimoRecuerdo.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(ultimoRecuerdo.get(), "Último recuerdo obtenido exitosamente"));
            } else {
                return ResponseEntity.ok(ApiResponse.success(null, "No hay recuerdos disponibles"));
            }

        } catch (Exception e) {
            log.error("Error al obtener último recuerdo", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener el último recuerdo: " + e.getMessage()));
        }
    }

    /**
     * Obtener línea de tiempo completa
     */
    @GetMapping("/linea-tiempo")
    public ResponseEntity<ApiResponse<List<RecuerdoDTO>>> obtenerLineaTiempo(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<RecuerdoDTO> recuerdos = recuerdoService.obtenerLineaTiempo(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(recuerdos,
                    "Línea de tiempo obtenida exitosamente. Total: " + recuerdos.size() + " recuerdos"));

        } catch (Exception e) {
            log.error("Error al obtener línea de tiempo", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener la línea de tiempo: " + e.getMessage()));
        }
    }

    /**
     * Crear nuevo recuerdo
     */
    @PostMapping
    public ResponseEntity<ApiResponse<RecuerdoDTO>> crearRecuerdo(
            @Valid @RequestBody CrearRecuerdoRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(httpRequest);

            RecuerdoDTO recuerdoDTO = RecuerdoDTO.builder()
                    .titulo(request.getTitulo())
                    .contenido(request.getContenido())
                    .fechaRecuerdo(request.getFechaRecuerdo())
                    .ubicacion(request.getUbicacion())
                    .esFavorito(request.getEsFavorito() != null ? request.getEsFavorito() : false)
                    .categorias(request.getCategorias())
                    .build();

            RecuerdoDTO recuerdoCreado = recuerdoService.crearRecuerdo(usuarioId, recuerdoDTO);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(recuerdoCreado, "Recuerdo creado exitosamente"));

        } catch (Exception e) {
            log.error("Error al crear recuerdo", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear el recuerdo: " + e.getMessage()));
        }
    }

    /**
     * Obtener recuerdo específico por ID

    @GetMapping("/{recuerdoId}")
    public ResponseEntity<ApiResponse<RecuerdoDTO>> obtenerRecuerdo(
            @PathVariable Long recuerdoId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            Optional<RecuerdoDTO> recuerdo = recuerdoService.obtenerRecuerdoPorId(usuarioId, recuerdoId);

            if (recuerdo.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(recuerdo.get(), "Recuerdo obtenido exitosamente"));
            } else {
                return ResponseEntity.notFound().build();
            }

        } catch (Exception e) {
            log.error("Error al obtener recuerdo: {}", recuerdoId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener el recuerdo: " + e.getMessage()));
        }
    }
     */
    /**
     * Actualizar recuerdo
     */
    @PutMapping("/{recuerdoId}")
    public ResponseEntity<ApiResponse<RecuerdoDTO>> actualizarRecuerdo(
            @PathVariable Long recuerdoId,
            @Valid @RequestBody ActualizarRecuerdoRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(httpRequest);

            RecuerdoDTO recuerdoDTO = RecuerdoDTO.builder()
                    .titulo(request.getTitulo())
                    .contenido(request.getContenido())
                    .fechaRecuerdo(request.getFechaRecuerdo())
                    .ubicacion(request.getUbicacion())
                    .categorias(request.getCategorias())
                    .build();

            RecuerdoDTO recuerdoActualizado = recuerdoService.actualizarRecuerdo(usuarioId, recuerdoId, recuerdoDTO);

            return ResponseEntity.ok(ApiResponse.success(recuerdoActualizado, "Recuerdo actualizado exitosamente"));

        } catch (Exception e) {
            log.error("Error al actualizar recuerdo: {}", recuerdoId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar el recuerdo: " + e.getMessage()));
        }
    }

    /**
     * Marcar/desmarcar como favorito
     */
    @PatchMapping("/{recuerdoId}/favorito")
    public ResponseEntity<ApiResponse<RecuerdoDTO>> toggleFavorito(
            @PathVariable Long recuerdoId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            RecuerdoDTO recuerdoActualizado = recuerdoService.toggleFavorito(usuarioId, recuerdoId);

            String mensaje = recuerdoActualizado.getEsFavorito()
                    ? "Recuerdo marcado como favorito"
                    : "Recuerdo desmarcado como favorito";

            return ResponseEntity.ok(ApiResponse.success(recuerdoActualizado, mensaje));

        } catch (Exception e) {
            log.error("Error al cambiar favorito: {}", recuerdoId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al cambiar estado de favorito: " + e.getMessage()));
        }
    }

    /**
     * Obtener recuerdos favoritos
     */
    @GetMapping("/favoritos")
    public ResponseEntity<ApiResponse<List<RecuerdoDTO>>> obtenerRecuerdosFavoritos(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<RecuerdoDTO> favoritos = recuerdoService.obtenerRecuerdosFavoritos(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(favoritos,
                    "Recuerdos favoritos obtenidos exitosamente. Total: " + favoritos.size()));

        } catch (Exception e) {
            log.error("Error al obtener favoritos", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener recuerdos favoritos: " + e.getMessage()));
        }
    }

    /**
     * Filtrar recuerdos por categoría
     */
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<ApiResponse<List<RecuerdoDTO>>> obtenerRecuerdosPorCategoria(
            @PathVariable Long categoriaId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<RecuerdoDTO> recuerdos = recuerdoService.obtenerRecuerdosPorCategoria(usuarioId, categoriaId);

            return ResponseEntity.ok(ApiResponse.success(recuerdos,
                    "Recuerdos filtrados por categoría. Total: " + recuerdos.size()));

        } catch (Exception e) {
            log.error("Error al filtrar por categoría: {}", categoriaId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al filtrar por categoría: " + e.getMessage()));
        }
    }

    /**
     * Eliminar recuerdo (soft delete)
     */
    @DeleteMapping("/{recuerdoId}")
    public ResponseEntity<ApiResponse<Void>> eliminarRecuerdo(
            @PathVariable Long recuerdoId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            recuerdoService.eliminarRecuerdo(usuarioId, recuerdoId);

            return ResponseEntity.ok(ApiResponse.success(null, "Recuerdo eliminado exitosamente"));

        } catch (Exception e) {
            log.error("Error al eliminar recuerdo: {}", recuerdoId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar el recuerdo: " + e.getMessage()));
        }
    }

    // Método auxiliar para extraer usuario del token JWT
    private Long obtenerUsuarioIdDelToken(HttpServletRequest request) {
        String token = jwtUtils.getJwtFromCookies(request);
        if(token == null ){
            String headerAuth = request.getHeader("Authorization");
            if(headerAuth != null && headerAuth.startsWith("Bearer ")){
                token = headerAuth.substring(7);
            }
        }

        if (token != null && jwtUtils.validateJwtToken(token)) {
            String username = jwtUtils.getUserNameFromJwtToken(token);
            User user = userRepository.findByUsername(username)
                    .orElseThrow(()->new RuntimeException("Usuario no encontrado"));
            return user.getId();
        }
        throw new IllegalArgumentException("Token inválido o no proporcionado");
    }
}
