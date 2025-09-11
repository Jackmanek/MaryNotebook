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
public class RecuerdoDelDiaDTO {
    private RecuerdoDTO recuerdo;
    private LocalDate fechaMostrado;
    private Boolean fueVisto;
    private String mensajeMotivacional;
}
