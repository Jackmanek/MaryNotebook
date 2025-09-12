package com.marynotebook.MaryNotebook.controller;

import com.marynotebook.MaryNotebook.dto.RecuerdoDelDiaDTO;
import com.marynotebook.MaryNotebook.dto.response.ApiResponse;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.UserRepository;
import com.marynotebook.MaryNotebook.security.jwt.JwtUtils;
import com.marynotebook.MaryNotebook.service.RecuerdoDelDiaService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/recuerdo-del-dia")
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class RecuerdoDelDiaController {

    @Autowired
    private UserRepository userRepository;
    private final RecuerdoDelDiaService recuerdoDelDiaService;
    private final JwtUtils jwtUtils;;

    public RecuerdoDelDiaController(RecuerdoDelDiaService recuerdoDelDiaService, JwtUtils jwtUtils) {
        this.recuerdoDelDiaService = recuerdoDelDiaService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Obtener el recuerdo del día actual
     */
    @GetMapping
    public ResponseEntity<ApiResponse<RecuerdoDelDiaDTO>> obtenerRecuerdoDelDia(HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            Optional<RecuerdoDelDiaDTO> recuerdoDelDia = recuerdoDelDiaService.obtenerRecuerdoDelDia(usuarioId);

            if (recuerdoDelDia.isPresent()) {
                return ResponseEntity.ok(ApiResponse.success(recuerdoDelDia.get(), "Recuerdo del día obtenido exitosamente"));
            } else {
                return ResponseEntity.ok(ApiResponse.success(null, "No hay recuerdo del día disponible"));
            }

        } catch (Exception e) {
            log.error("Error al obtener recuerdo del día", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener recuerdo del día: " + e.getMessage()));
        }
    }

    /**
     * Marcar el recuerdo del día como visto
     */
    @PatchMapping("/marcar-visto")
    public ResponseEntity<ApiResponse<Void>> marcarComoVisto(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            recuerdoDelDiaService.marcarComoVisto(usuarioId, fecha);

            return ResponseEntity.ok(ApiResponse.success(null, "Recuerdo marcado como visto"));

        } catch (Exception e) {
            log.error("Error al marcar como visto", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al marcar como visto: " + e.getMessage()));
        }
    }

    /**
     * Obtener historial de recuerdos del día
     */
    @GetMapping("/historial")
    public ResponseEntity<ApiResponse<List<RecuerdoDelDiaDTO>>> obtenerHistorial(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            // Si no se proporcionan fechas, usar último mes
            if (desde == null) desde = LocalDate.now().minusMonths(1);
            if (hasta == null) hasta = LocalDate.now();

            List<RecuerdoDelDiaDTO> historial = recuerdoDelDiaService.obtenerHistorial(usuarioId, desde, hasta);

            return ResponseEntity.ok(ApiResponse.success(historial,
                    "Historial obtenido exitosamente. Total: " + historial.size()));

        } catch (Exception e) {
            log.error("Error al obtener historial", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener historial: " + e.getMessage()));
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
