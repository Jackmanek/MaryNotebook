package com.marynotebook.MaryNotebook.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recuerdos")
public class Recuerdo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "CLOB")
    private String contenido;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_recuerdo") // La fecha del evento recordado
    private LocalDate fechaRecuerdo;

    @Column(name = "ubicacion", length = 500)
    private String ubicacion;

    @Enumerated(EnumType.STRING)
    private EstadoRecuerdo estado = EstadoRecuerdo.ACTIVO;

    @Column(name = "es_favorito")
    private Boolean esFavorito = false;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "recuerdo", cascade = CascadeType.ALL)
    private List<ImagenRecuerdo> imagenes = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "recuerdo_categoria",
            joinColumns = @JoinColumn(name = "recuerdo_id"),
            inverseJoinColumns = @JoinColumn(name = "categoria_id")
    )
    private List<Categoria> categorias = new ArrayList<>();

    public Recuerdo() {
    }

    public Recuerdo(Long id, String titulo, String contenido, LocalDateTime fechaCreacion, LocalDate fechaRecuerdo, String ubicacion, EstadoRecuerdo estado, Boolean esFavorito, User user, List<ImagenRecuerdo> imagenes, List<Categoria> categorias) {
        this.id = id;
        this.titulo = titulo;
        this.contenido = contenido;
        this.fechaCreacion = fechaCreacion;
        this.fechaRecuerdo = fechaRecuerdo;
        this.ubicacion = ubicacion;
        this.estado = estado;
        this.esFavorito = esFavorito;
        this.user = user;
        this.imagenes = imagenes;
        this.categorias = categorias;
    }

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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<ImagenRecuerdo> getImagenes() {
        return imagenes;
    }

    public void setImagenes(List<ImagenRecuerdo> imagenes) {
        this.imagenes = imagenes;
    }

    public List<Categoria> getCategorias() {
        return categorias;
    }

    public void setCategorias(List<Categoria> categorias) {
        this.categorias = categorias;
    }
}
