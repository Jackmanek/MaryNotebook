package com.marynotebook.MaryNotebook.dto;

import com.marynotebook.MaryNotebook.entity.EstadoRecuerdo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecuerdoDTO {
    private Long id;
    private String titulo;
    private String contenido;
    private LocalDateTime fechaCreacion;
    private LocalDate fechaRecuerdo;
    private String ubicacion;
    private EstadoRecuerdo estado;
    private Boolean esFavorito;
    private List<CategoriaDTO> categorias;
    private List<ImagenRecuerdoDTO> imagenes;
    private String imagenPrincipal;
}
