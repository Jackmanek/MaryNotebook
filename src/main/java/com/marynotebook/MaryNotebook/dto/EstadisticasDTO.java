package com.marynotebook.MaryNotebook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticasDTO {
    private Integer totalRecuerdos;
    private Integer totalImagenes;
    private LocalDate primerRecuerdo;
    private LocalDate ultimoRecuerdo;
    private String categoriaMasUsada;
    private Map<String, Integer> recuerzosPorMes;
    private List<CategoriaDTO> categoriasConConteo;
}
