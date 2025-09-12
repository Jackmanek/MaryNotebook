package com.marynotebook.MaryNotebook.controller;

import com.marynotebook.MaryNotebook.dto.ImagenRecuerdoDTO;
import com.marynotebook.MaryNotebook.dto.response.ApiResponse;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.UserRepository;
import com.marynotebook.MaryNotebook.security.jwt.JwtUtils;
import com.marynotebook.MaryNotebook.service.ImagenService;
import com.marynotebook.MaryNotebook.service.StorageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recuerdos/{recuerdoId}/imagenes")
@CrossOrigin(origins = "*")
@Validated
@Slf4j
public class ImagenController {

    @Autowired
    private UserRepository userRepository;
    private final ImagenService imagenService;
    private final StorageService storageService;
    private final JwtUtils jwtUtils;;

    public ImagenController(ImagenService imagenService, StorageService storageService, JwtUtils jwtUtils) {
        this.imagenService = imagenService;
        this.storageService = storageService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Subir imagen a un recuerdo
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ImagenRecuerdoDTO>> subirImagen(
            @PathVariable Long recuerdoId,
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(required = false) String descripcion,
            @RequestParam(defaultValue = "false") Boolean esPrincipal,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            ImagenRecuerdoDTO imagenSubida = imagenService.subirImagen(usuarioId, recuerdoId, archivo, descripcion, esPrincipal);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(imagenSubida, "Imagen subida exitosamente"));

        } catch (Exception e) {
            log.error("Error al subir imagen para recuerdo: {}", recuerdoId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al subir imagen: " + e.getMessage()));
        }
    }

    /**
     * Obtener todas las imágenes de un recuerdo
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ImagenRecuerdoDTO>>> obtenerImagenes(
            @PathVariable Long recuerdoId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<ImagenRecuerdoDTO> imagenes = imagenService.obtenerImagenesRecuerdo(usuarioId, recuerdoId);

            return ResponseEntity.ok(ApiResponse.success(imagenes,
                    "Imágenes obtenidas exitosamente. Total: " + imagenes.size()));

        } catch (Exception e) {
            log.error("Error al obtener imágenes del recuerdo: {}", recuerdoId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al obtener imágenes: " + e.getMessage()));
        }
    }

    /**
     * Descargar/mostrar imagen
     */
    @GetMapping("/{imagenId}/archivo")
    public ResponseEntity<Resource> descargarImagen(
            @PathVariable Long recuerdoId,
            @PathVariable Long imagenId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            // Verificar permisos y obtener ruta
            ImagenRecuerdoDTO imagen = imagenService.obtenerImagenPorId(usuarioId, recuerdoId, imagenId);
            Resource archivo = storageService.cargarArchivo(imagen.getRutaArchivo());

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(determinarTipoContenido(imagen.getRutaArchivo())))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + imagen.getNombreArchivo() + "\"")
                    .body(archivo);

        } catch (Exception e) {
            log.error("Error al descargar imagen: {}", imagenId, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Establecer imagen como principal
     */
    @PatchMapping("/{imagenId}/principal")
    public ResponseEntity<ApiResponse<ImagenRecuerdoDTO>> establecerImagenPrincipal(
            @PathVariable Long recuerdoId,
            @PathVariable Long imagenId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            ImagenRecuerdoDTO imagenActualizada = imagenService.establecerImagenPrincipal(usuarioId, recuerdoId, imagenId);

            return ResponseEntity.ok(ApiResponse.success(imagenActualizada, "Imagen establecida como principal"));

        } catch (Exception e) {
            log.error("Error al establecer imagen principal: {}", imagenId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al establecer imagen principal: " + e.getMessage()));
        }
    }

    /**
     * Reordenar imágenes
     */
    @PutMapping("/reordenar")
    public ResponseEntity<ApiResponse<List<ImagenRecuerdoDTO>>> reordenarImagenes(
            @PathVariable Long recuerdoId,
            @RequestBody List<Long> nuevoOrden,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            List<ImagenRecuerdoDTO> imagenesReordenadas = imagenService.reordenarImagenes(usuarioId, recuerdoId, nuevoOrden);

            return ResponseEntity.ok(ApiResponse.success(imagenesReordenadas, "Imágenes reordenadas exitosamente"));

        } catch (Exception e) {
            log.error("Error al reordenar imágenes del recuerdo: {}", recuerdoId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al reordenar imágenes: " + e.getMessage()));
        }
    }

    /**
     * Eliminar imagen
     */
    @DeleteMapping("/{imagenId}")
    public ResponseEntity<ApiResponse<Void>> eliminarImagen(
            @PathVariable Long recuerdoId,
            @PathVariable Long imagenId,
            HttpServletRequest request) {
        try {
            Long usuarioId = obtenerUsuarioIdDelToken(request);

            imagenService.eliminarImagen(usuarioId, recuerdoId, imagenId);

            return ResponseEntity.ok(ApiResponse.success(null, "Imagen eliminada exitosamente"));

        } catch (Exception e) {
            log.error("Error al eliminar imagen: {}", imagenId, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Error al eliminar imagen: " + e.getMessage()));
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

    private String determinarTipoContenido(String rutaArchivo) {
        String extension = rutaArchivo.toLowerCase();
        if (extension.endsWith(".jpg") || extension.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (extension.endsWith(".png")) {
            return "image/png";
        } else if (extension.endsWith(".gif")) {
            return "image/gif";
        }
        return "image/jpeg"; // Por defecto
    }
}

