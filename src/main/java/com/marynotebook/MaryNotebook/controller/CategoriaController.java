package com.marynotebook.MaryNotebook.controller;

import com.marynotebook.MaryNotebook.dto.CategoriaDTO;
import com.marynotebook.MaryNotebook.dto.request.ActualizarCategoriaRequest;
import com.marynotebook.MaryNotebook.dto.request.CrearCategoriaRequest;
import com.marynotebook.MaryNotebook.dto.response.ApiResponse;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.UserRepository;
import com.marynotebook.MaryNotebook.security.jwt.JwtUtils;
import com.marynotebook.MaryNotebook.service.CategoriaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class CategoriaController {


    @Autowired
    private UserRepository userRepository;
    private final CategoriaService categoriaService;
    private final JwtUtils jwtUtils;

    public CategoriaController(CategoriaService categoriaService, JwtUtils jwtUtils) {
        this.categoriaService = categoriaService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Obtener todas las categorías del usuario
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoriaDTO>>> obtenerCategorias(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<CategoriaDTO> categorias = categoriaService.obtenerCategorias(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(categorias,
                    "Categorías obtenidas exitosamente. Total: " + categorias.size()));

        } catch (Exception e) {
            log.error("Error al obtener categorías", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener categorías: " + e.getMessage()));
        }
    }

    /**
     * Crear nueva categoría
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CategoriaDTO>> crearCategoria(
            @Valid @RequestBody CrearCategoriaRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(httpRequest);

            CategoriaDTO categoriaDTO = CategoriaDTO.builder()
                    .nombre(request.getNombre())
                    .color(request.getColor())
                    .icono(request.getIcono())
                    .build();

            CategoriaDTO categoriaCreada = categoriaService.crearCategoria(usuarioId, categoriaDTO);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(categoriaCreada, "Categoría creada exitosamente"));

        } catch (Exception e) {
            log.error("Error al crear categoría", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al crear categoría: " + e.getMessage()));
        }
    }

    /**
     * Obtener estadísticas de categorías (con conteo de recuerdos)
     */
    @GetMapping("/estadisticas")
    public ResponseEntity<ApiResponse<List<CategoriaDTO>>> obtenerEstadisticasCategorias(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<CategoriaDTO> estadisticas = categoriaService.obtenerCategoriasConConteo(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(estadisticas, "Estadísticas de categorías obtenidas exitosamente"));

        } catch (Exception e) {
            log.error("Error al obtener estadísticas de categorías", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener estadísticas: " + e.getMessage()));
        }
    }

    /**
     * Actualizar categoría
     */
    @PutMapping("/{categoriaId}")
    public ResponseEntity<ApiResponse<CategoriaDTO>> actualizarCategoria(
            @PathVariable Long categoriaId,
            @Valid @RequestBody ActualizarCategoriaRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(httpRequest);

            CategoriaDTO categoriaDTO = CategoriaDTO.builder()
                    .id(categoriaId)
                    .nombre(request.getNombre())
                    .color(request.getColor())
                    .icono(request.getIcono())
                    .build();

            CategoriaDTO categoriaActualizada = categoriaService.actualizarCategoria(usuarioId, categoriaDTO);

            return ResponseEntity.ok(ApiResponse.success(categoriaActualizada, "Categoría actualizada exitosamente"));

        } catch (Exception e) {
            log.error("Error al actualizar categoría: {}", categoriaId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar categoría: " + e.getMessage()));
        }
    }

    /**
     * Eliminar categoría
     */
    @DeleteMapping("/{categoriaId}")
    public ResponseEntity<ApiResponse<Void>> eliminarCategoria(
            @PathVariable Long categoriaId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            categoriaService.eliminarCategoria(usuarioId, categoriaId);

            return ResponseEntity.ok(ApiResponse.success(null, "Categoría eliminada exitosamente"));

        } catch (Exception e) {
            log.error("Error al eliminar categoría: {}", categoriaId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar categoría: " + e.getMessage()));
        }
    }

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

