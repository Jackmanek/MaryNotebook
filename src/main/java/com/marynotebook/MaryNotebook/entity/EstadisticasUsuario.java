package com.marynotebook.MaryNotebook.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "estadisticas_user")
@Data
@Builder
public class EstadisticasUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(name = "total_recuerdos")
    private Integer totalRecuerdos = 0;

    @Column(name = "total_imagenes")
    private Integer totalImagenes = 0;

    @Column(name = "primer_recuerdo")
    private LocalDate primerRecuerdo;

    @Column(name = "ultimo_recuerdo")
    private LocalDate ultimoRecuerdo;

    @Column(name = "categoria_mas_usada")
    private String categoriaMasUsada;

    public EstadisticasUsuario() {
    }

    public EstadisticasUsuario(Long id, User user, Integer totalRecuerdos, Integer totalImagenes, LocalDate primerRecuerdo, LocalDate ultimoRecuerdo, String categoriaMasUsada) {
        this.id = id;
        this.user = user;
        this.totalRecuerdos = totalRecuerdos;
        this.totalImagenes = totalImagenes;
        this.primerRecuerdo = primerRecuerdo;
        this.ultimoRecuerdo = ultimoRecuerdo;
        this.categoriaMasUsada = categoriaMasUsada;
    }

    public Long getId() {

        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getTotalRecuerdos() {
        return totalRecuerdos;
    }

    public void setTotalRecuerdos(Integer totalRecuerdos) {
        this.totalRecuerdos = totalRecuerdos;
    }

    public Integer getTotalImagenes() {
        return totalImagenes;
    }

    public void setTotalImagenes(Integer totalImagenes) {
        this.totalImagenes = totalImagenes;
    }

    public LocalDate getPrimerRecuerdo() {
        return primerRecuerdo;
    }

    public void setPrimerRecuerdo(LocalDate primerRecuerdo) {
        this.primerRecuerdo = primerRecuerdo;
    }

    public LocalDate getUltimoRecuerdo() {
        return ultimoRecuerdo;
    }

    public void setUltimoRecuerdo(LocalDate ultimoRecuerdo) {
        this.ultimoRecuerdo = ultimoRecuerdo;
    }

    public String getCategoriaMasUsada() {
        return categoriaMasUsada;
    }

    public void setCategoriaMasUsada(String categoriaMasUsada) {
        this.categoriaMasUsada = categoriaMasUsada;
    }
}
