package com.marynotebook.MaryNotebook.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagenRecuerdoDTO {
    private Long id;
    private String nombreArchivo;
    private String rutaArchivo;
    private String descripcion;
    private Boolean esPrincipal;
    private Integer ordenVisualizacion;
}
