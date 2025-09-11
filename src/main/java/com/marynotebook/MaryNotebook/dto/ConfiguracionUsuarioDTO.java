package com.marynotebook.MaryNotebook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracionUsuarioDTO {
    private Long id;
    private Boolean recordatorioDiarioActivo;
    private LocalTime horaRecordatorio;
    private String temaVisual;
    private String fuentePreferida;
    private Boolean mostrarUbicaciones;
}

