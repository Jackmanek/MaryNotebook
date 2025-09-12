package com.marynotebook.MaryNotebook.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

@Entity
@Table(name = "imagenes_recuerdo")
@Data
@Builder
public class ImagenRecuerdo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    @Column(name = "ruta_archivo", nullable = false, length = 500)
    private String rutaArchivo;

    @Column(name = "tipo_mime", length = 100)
    private String tipoMime;

    @Column(name = "tamanio")
    private Long tamanio;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "es_principal")
    private Boolean esPrincipal = false;

    @Column(name = "orden_visualizacion")
    private Integer ordenVisualizacion;

    @ManyToOne
    @JoinColumn(name = "recuerdo_id", nullable = false)
    private Recuerdo recuerdo;

    public ImagenRecuerdo() {
    }

    public ImagenRecuerdo(Long id, String nombreArchivo, String rutaArchivo, String tipoMime, Long tamanio, String descripcion, Boolean esPrincipal, Integer ordenVisualizacion, Recuerdo recuerdo) {
        this.id = id;
        this.nombreArchivo = nombreArchivo;
        this.rutaArchivo = rutaArchivo;
        this.tipoMime = tipoMime;
        this.tamanio = tamanio;
        this.descripcion = descripcion;
        this.esPrincipal = esPrincipal;
        this.ordenVisualizacion = ordenVisualizacion;
        this.recuerdo = recuerdo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public String getTipoMime() {
        return tipoMime;
    }

    public void setTipoMime(String tipoMime) {
        this.tipoMime = tipoMime;
    }

    public Long getTamanio() {
        return tamanio;
    }

    public void setTamanio(Long tamanio) {
        this.tamanio = tamanio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getEsPrincipal() {
        return esPrincipal;
    }

    public void setEsPrincipal(Boolean esPrincipal) {
        this.esPrincipal = esPrincipal;
    }

    public Integer getOrdenVisualizacion() {
        return ordenVisualizacion;
    }

    public void setOrdenVisualizacion(Integer ordenVisualizacion) {
        this.ordenVisualizacion = ordenVisualizacion;
    }

    public Recuerdo getRecuerdo() {
        return recuerdo;
    }

    public void setRecuerdo(Recuerdo recuerdo) {
        this.recuerdo = recuerdo;
    }
}
