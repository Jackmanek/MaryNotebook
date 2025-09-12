package com.marynotebook.MaryNotebook.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActualizarConfiguracionRequest {

    @NotNull(message = "El estado del recordatorio diario es obligatorio")
    private Boolean recordatorioDiarioActivo;

    @NotNull(message = "La hora del recordatorio es obligatoria")
    private LocalTime horaRecordatorio;

    @NotBlank(message = "El tema visual es obligatorio")
    @Pattern(regexp = "^(claro|oscuro|auto)$", message = "El tema debe ser: claro, oscuro o auto")
    private String temaVisual;

    @NotBlank(message = "La fuente preferida es obligatoria")
    @Pattern(regexp = "^(manuscrita|serif|sans-serif)$", message = "La fuente debe ser: manuscrita, serif o sans-serif")
    private String fuentePreferida;

    @NotNull(message = "La configuración de ubicaciones es obligatoria")
    private Boolean mostrarUbicaciones;
}

