package com.marynotebook.MaryNotebook.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

@Entity
@Table(name = "configuracion_usuario")
@Data
@Builder
public class ConfiguracionUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(name = "recordatorio_diario_activo")
    private Boolean recordatorioDiarioActivo = true;

    @Column(name = "hora_recordatorio")
    private LocalTime horaRecordatorio = LocalTime.of(9, 0); // 9:00 AM por defecto

    @Column(name = "tema_visual", length = 50)
    private String temaVisual = "claro";

    @Column(name = "fuente_preferida", length = 100)
    private String fuentePreferida = "manuscrita";

    @Column(name = "mostrar_ubicaciones")
    private Boolean mostrarUbicaciones = true;

    public ConfiguracionUsuario() {
    }

    public ConfiguracionUsuario(Long id, User user, Boolean recordatorioDiarioActivo, LocalTime horaRecordatorio, String temaVisual, String fuentePreferida, Boolean mostrarUbicaciones) {
        this.id = id;
        this.user = user;
        this.recordatorioDiarioActivo = recordatorioDiarioActivo;
        this.horaRecordatorio = horaRecordatorio;
        this.temaVisual = temaVisual;
        this.fuentePreferida = fuentePreferida;
        this.mostrarUbicaciones = mostrarUbicaciones;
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

    public void setUser(Usuario usuario) {
        this.user = user;
    }

    public Boolean getRecordatorioDiarioActivo() {
        return recordatorioDiarioActivo;
    }

    public void setRecordatorioDiarioActivo(Boolean recordatorioDiarioActivo) {
        this.recordatorioDiarioActivo = recordatorioDiarioActivo;
    }

    public LocalTime getHoraRecordatorio() {
        return horaRecordatorio;
    }

    public void setHoraRecordatorio(LocalTime horaRecordatorio) {
        this.horaRecordatorio = horaRecordatorio;
    }

    public String getTemaVisual() {
        return temaVisual;
    }

    public void setTemaVisual(String temaVisual) {
        this.temaVisual = temaVisual;
    }

    public String getFuentePreferida() {
        return fuentePreferida;
    }

    public void setFuentePreferida(String fuentePreferida) {
        this.fuentePreferida = fuentePreferida;
    }

    public Boolean getMostrarUbicaciones() {
        return mostrarUbicaciones;
    }

    public void setMostrarUbicaciones(Boolean mostrarUbicaciones) {
        this.mostrarUbicaciones = mostrarUbicaciones;
    }
}
