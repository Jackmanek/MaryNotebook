package com.marynotebook.MaryNotebook.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "recuerdo_del_dia")
@Data
@Builder
public class RecuerdoDelDia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "recuerdo_id", nullable = false)
    private Recuerdo recuerdo;

    @Column(name = "fecha_mostrado")
    private LocalDate fechaMostrado;

    @Column(name = "fue_visto")
    private Boolean fueVisto = false;

    public RecuerdoDelDia() {
    }

    public RecuerdoDelDia(Boolean fueVisto, LocalDate fechaMostrado, Recuerdo recuerdo, User user, Long id) {
        this.fueVisto = fueVisto;
        this.fechaMostrado = fechaMostrado;
        this.recuerdo = recuerdo;
        this.user = user;
        this.id = id;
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

    public Recuerdo getRecuerdo() {
        return recuerdo;
    }

    public void setRecuerdo(Recuerdo recuerdo) {
        this.recuerdo = recuerdo;
    }

    public LocalDate getFechaMostrado() {
        return fechaMostrado;
    }

    public void setFechaMostrado(LocalDate fechaMostrado) {
        this.fechaMostrado = fechaMostrado;
    }

    public Boolean getFueVisto() {
        return fueVisto;
    }

    public void setFueVisto(Boolean fueVisto) {
        this.fueVisto = fueVisto;
    }
}
