package com.marynotebook.MaryNotebook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenEstadisticasDTO {

    private Integer totalRecuerdos;
    private Integer recuerdosEsteAño;
    private Integer recuerdosEsteMes;
    private String categoriaMasUsada;
    private LocalDate ultimaActividad;
    private Integer diasConsecutivosConRecuerdos;
    private Double promedioRecuerdosPorMes;
}
