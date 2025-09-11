package com.marynotebook.MaryNotebook.config;

import com.marynotebook.MaryNotebook.dto.CategoriaDTO;
import com.marynotebook.MaryNotebook.dto.RecuerdoDTO;
import com.marynotebook.MaryNotebook.entity.Categoria;
import com.marynotebook.MaryNotebook.entity.Recuerdo;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        // Configuraciones personalizadas
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE);

        // Configuraciones específicas para tus entidades
        configureRecuerdoMapping(mapper);
        configureCategoriaMapping(mapper);

        return mapper;
    }

    /**
     * Configuración específica para mapeo de Recuerdo -> RecuerdoDTO
     */
    private void configureRecuerdoMapping(ModelMapper mapper) {
        // Mapeo de Recuerdo a RecuerdoDTO
        mapper.createTypeMap(Recuerdo.class, RecuerdoDTO.class)
                .addMapping(src -> src.getUser().getId(), RecuerdoDTO::setUserId)
                .addMappings(mapping -> {
                    mapping.skip(RecuerdoDTO::setImagenPrincipal); // Lo manejamos manualmente
                });

        // Mapeo de RecuerdoDTO a Recuerdo
        mapper.createTypeMap(RecuerdoDTO.class, Recuerdo.class)
                .addMappings(mapping -> {
                    mapping.skip(Recuerdo::setId); // Para creación
                    mapping.skip(Recuerdo::setFechaCreacion); // Lo manejamos manualmente
                    mapping.skip(Recuerdo::setUsuario); // Lo seteamos manualmente
                });
    }

    /**
     * Configuración específica para mapeo de Categoria
     */
    private void configureCategoriaMapping(ModelMapper mapper) {
        mapper.createTypeMap(Categoria.class, CategoriaDTO.class)
                .addMappings(mapping -> {
                    mapping.skip(CategoriaDTO::setCantidadRecuerdos); // Lo calculamos manualmente
                });
    }
}
