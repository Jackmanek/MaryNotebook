package com.marynotebook.MaryNotebook.entity;

import jakarta.persistence.*;
import lombok.Builder;


import java.util.ArrayList;
import java.util.List;

@Entity
@Builder
@Table(name = "categorias")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 7) // Para colores hex como #FF5733
    private String color;

    @Column(length = 50) // Para iconos (nombres de iconos)
    private String icono;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToMany(mappedBy = "categorias")
    private List<Recuerdo> recuerdos = new ArrayList<>();

    public Categoria() {
    }

    public Categoria(Long id, String nombre, String color, String icono, User User, List<Recuerdo> recuerdos) {
        this.id = id;
        this.nombre = nombre;
        this.color = color;
        this.icono = icono;
        this.user = user;
        this.recuerdos = recuerdos;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getIcono() {
        return icono;
    }

    public void setIcono(String icono) {
        this.icono = icono;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Recuerdo> getRecuerdos() {
        return recuerdos;
    }

    public void setRecuerdos(List<Recuerdo> recuerdos) {
        this.recuerdos = recuerdos;
    }
}
