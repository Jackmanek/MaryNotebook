package com.marynotebook.MaryNotebook.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class StorageService {

    @Value("${app.storage.base-path:./uploads}")
    private String basePath;

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(basePath));
            log.info("Directorio de almacenamiento creado/verificado: {}", basePath);
        } catch (IOException e) {
            log.error("Error al crear directorio de almacenamiento", e);
            throw new RuntimeException("No se pudo inicializar el almacenamiento", e);
        }
    }

    /**
     * Guardar imagen en el sistema de archivos
     */
    public String guardarImagen(MultipartFile archivo, Long usuarioId, Long recuerdoId) throws IOException {
        // Crear estructura de directorios: uploads/usuario_{id}/recuerdo_{id}/
        String directorioUsuario = "usuario_" + usuarioId;
        String directorioRecuerdo = "recuerdo_" + recuerdoId;

        Path rutaCompleta = Paths.get(basePath, directorioUsuario, directorioRecuerdo);
        Files.createDirectories(rutaCompleta);

        // Generar nombre único para el archivo
        String extension = getExtensionArchivo(archivo.getOriginalFilename());
        String nombreArchivo = UUID.randomUUID().toString() + "." + extension;

        Path rutaArchivo = rutaCompleta.resolve(nombreArchivo);

        // Guardar archivo
        try (InputStream inputStream = archivo.getInputStream()) {
            Files.copy(inputStream, rutaArchivo, StandardCopyOption.REPLACE_EXISTING);
        }

        // Retornar ruta relativa
        return Paths.get(directorioUsuario, directorioRecuerdo, nombreArchivo).toString();
    }

    /**
     * Eliminar imagen del sistema de archivos
     */
    public void eliminarImagen(String rutaRelativa) throws IOException {
        Path rutaCompleta = Paths.get(basePath, rutaRelativa);
        Files.deleteIfExists(rutaCompleta);
        log.info("Archivo eliminado: {}", rutaCompleta);
    }

    /**
     * Obtener archivo como Resource
     */
    public Resource cargarArchivo(String rutaRelativa) {
        try {
            Path archivo = Paths.get(basePath, rutaRelativa);
            Resource resource = new UrlResource(archivo.toUri());

            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("No se pudo leer el archivo: " + rutaRelativa);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error al cargar archivo: " + rutaRelativa, e);
        }
    }

    private String getExtensionArchivo(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isEmpty()) {
            return "jpg";
        }

        int ultimoPunto = nombreArchivo.lastIndexOf('.');
        if (ultimoPunto == -1) {
            return "jpg";
        }

        return nombreArchivo.substring(ultimoPunto + 1).toLowerCase();
    }
}