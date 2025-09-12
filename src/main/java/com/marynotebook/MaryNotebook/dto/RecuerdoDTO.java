package com.marynotebook.MaryNotebook.dto;

import com.marynotebook.MaryNotebook.entity.EstadoRecuerdo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecuerdoDTO {
    private Long id;
    private String titulo;
    private String contenido;
    private LocalDateTime fechaCreacion;
    private LocalDate fechaRecuerdo;
    private String ubicacion;
    private EstadoRecuerdo estado;
    private Boolean esFavorito;
    private List<CategoriaDTO> categorias;
    private List<ImagenRecuerdoDTO> imagenes;
    private String imagenPrincipal;
    private Long userId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDate getFechaRecuerdo() {
        return fechaRecuerdo;
    }

    public void setFechaRecuerdo(LocalDate fechaRecuerdo) {
        this.fechaRecuerdo = fechaRecuerdo;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public EstadoRecuerdo getEstado() {
        return estado;
    }

    public void setEstado(EstadoRecuerdo estado) {
        this.estado = estado;
    }

    public Boolean getEsFavorito() {
        return esFavorito;
    }

    public void setEsFavorito(Boolean esFavorito) {
        this.esFavorito = esFavorito;
    }

    public List<CategoriaDTO> getCategorias() {
        return categorias;
    }

    public void setCategorias(List<CategoriaDTO> categorias) {
        this.categorias = categorias;
    }

    public List<ImagenRecuerdoDTO> getImagenes() {
        return imagenes;
    }

    public void setImagenes(List<ImagenRecuerdoDTO> imagenes) {
        this.imagenes = imagenes;
    }

    public String getImagenPrincipal() {
        return imagenPrincipal;
    }

    public void setImagenPrincipal(String imagenPrincipal) {
        this.imagenPrincipal = imagenPrincipal;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
