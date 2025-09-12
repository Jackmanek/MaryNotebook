package com.marynotebook.MaryNotebook.controller;

import com.marynotebook.MaryNotebook.dto.EstadisticasDTO;
import com.marynotebook.MaryNotebook.dto.ResumenEstadisticasDTO;
import com.marynotebook.MaryNotebook.dto.response.ApiResponse;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.UserRepository;
import com.marynotebook.MaryNotebook.security.jwt.JwtUtils;
import com.marynotebook.MaryNotebook.service.EstadisticasUsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/estadisticas")
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class EstadisticasController {

    @Autowired
    private UserRepository userRepository;
    private final EstadisticasUsuarioService estadisticasService;
    private final JwtUtils jwtUtils;

    public EstadisticasController(EstadisticasUsuarioService estadisticasService, JwtUtils jwtUtils) {
        this.estadisticasService = estadisticasService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Obtener estadísticas completas del usuario
     */
    @GetMapping
    public ResponseEntity<ApiResponse<EstadisticasDTO>> obtenerEstadisticas(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            EstadisticasDTO estadisticas = estadisticasService.obtenerEstadisticas(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(estadisticas, "Estadísticas obtenidas exitosamente"));

        } catch (Exception e) {
            log.error("Error al obtener estadísticas", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener estadísticas: " + e.getMessage()));
        }
    }

    /**
     * Obtener resumen rápido (para dashboard)
     */
    @GetMapping("/resumen")
    public ResponseEntity<ApiResponse<ResumenEstadisticasDTO>> obtenerResumen(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            ResumenEstadisticasDTO resumen = estadisticasService.obtenerResumen(usuarioId);

            return ResponseEntity.ok(ApiResponse.success(resumen, "Resumen obtenido exitosamente"));

        } catch (Exception e) {
            log.error("Error al obtener resumen", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener resumen: " + e.getMessage()));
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
