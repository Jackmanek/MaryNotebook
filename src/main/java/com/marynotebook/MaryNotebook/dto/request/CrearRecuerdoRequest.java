package com.marynotebook.MaryNotebook.dto.request;

import com.marynotebook.MaryNotebook.dto.CategoriaDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrearRecuerdoRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 200, message = "El título no puede exceder 200 caracteres")
    private String titulo;

    @Size(max = 5000, message = "El contenido no puede exceder 5000 caracteres")
    private String contenido;

    @NotNull(message = "La fecha del recuerdo es obligatoria")
    @PastOrPresent(message = "La fecha del recuerdo no puede ser futura")
    private LocalDate fechaRecuerdo;

    @Size(max = 500, message = "La ubicación no puede exceder 500 caracteres")
    private String ubicacion;

    private Boolean esFavorito;

    @Valid
    private List<CategoriaDTO> categorias;
}