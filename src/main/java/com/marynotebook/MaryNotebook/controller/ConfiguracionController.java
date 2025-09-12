package com.marynotebook.MaryNotebook.controller;

import com.marynotebook.MaryNotebook.dto.ConfiguracionUsuarioDTO;
import com.marynotebook.MaryNotebook.dto.request.ActualizarConfiguracionRequest;
import com.marynotebook.MaryNotebook.dto.response.ApiResponse;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.UserRepository;
import com.marynotebook.MaryNotebook.security.jwt.JwtUtils;
import com.marynotebook.MaryNotebook.service.ConfiguracionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/configuracion")
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class ConfiguracionController {

    @Autowired
    private UserRepository userRepository;
    private final ConfiguracionService configuracionService;
    private final JwtUtils jwtUtils;

    public ConfiguracionController(ConfiguracionService configuracionService, JwtUtils jwtUtils) {
        this.configuracionService = configuracionService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Obtener configuración del usuario
     */
    @GetMapping
    public ResponseEntity<ApiResponse<ConfiguracionUsuarioDTO>> obtenerConfiguracion(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            ConfiguracionUsuarioDTO configuracion = configuracionService.obtenerConfiguracion(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(configuracion, "Configuración obtenida exitosamente"));

        } catch (Exception e) {
            log.error("Error al obtener configuración", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener configuración: " + e.getMessage()));
        }
    }

    /**
     * Actualizar configuración del usuario
     */
    @PutMapping
    public ResponseEntity<ApiResponse<ConfiguracionUsuarioDTO>> actualizarConfiguracion(
            @Valid @RequestBody ActualizarConfiguracionRequest request,
            HttpServletRequest httpRequest) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(httpRequest);

            ConfiguracionUsuarioDTO configuracionDTO = ConfiguracionUsuarioDTO.builder()
                    .recordatorioDiarioActivo(request.getRecordatorioDiarioActivo())
                    .horaRecordatorio(request.getHoraRecordatorio())
                    .temaVisual(request.getTemaVisual())
                    .fuentePreferida(request.getFuentePreferida())
                    .mostrarUbicaciones(request.getMostrarUbicaciones())
                    .build();

            ConfiguracionUsuarioDTO configuracionActualizada = configuracionService.actualizarConfiguracion(usuarioId, configuracionDTO);

            return ResponseEntity.ok(ApiResponse.success(configuracionActualizada, "Configuración actualizada exitosamente"));

        } catch (Exception e) {
            log.error("Error al actualizar configuración", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al actualizar configuración: " + e.getMessage()));
        }
    }

    /**
     * Restablecer configuración a valores por defecto
     */
    @PostMapping("/restablecer")
    public ResponseEntity<ApiResponse<ConfiguracionUsuarioDTO>> restablecerConfiguracion(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            ConfiguracionUsuarioDTO configuracionRestablecida = configuracionService.restablecerConfiguracion(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(configuracionRestablecida, "Configuración restablecida exitosamente"));

        } catch (Exception e) {
            log.error("Error al restablecer configuración", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al restablecer configuración: " + e.getMessage()));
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
