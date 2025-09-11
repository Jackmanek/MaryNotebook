package com.marynotebook.MaryNotebook.service;

import com.marynotebook.MaryNotebook.repository.ConfiguracionUsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
public class ConfiguracionService {

    private final ConfiguracionUsuarioRepository configuracionRepository;
    private final ModelMapper modelMapper;

    public ConfiguracionService(ConfiguracionUsuarioRepository configuracionRepository, ModelMapper modelMapper) {
        this.configuracionRepository = configuracionRepository;
        this.modelMapper = modelMapper;
    }

    /**
     * Obtener configuración del usuario
     */
    @Transactional(readOnly = true)
    public ConfiguracionUsuarioDTO obtenerConfiguracion(Long usuarioId) {
        ConfiguracionUsuario configuracion = configuracionRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> crearConfiguracionPorDefecto(usuarioId));

        return modelMapper.map(configuracion, ConfiguracionUsuarioDTO.class);
    }

    /**
     * Actualizar configuración del usuario
     */
    public ConfiguracionUsuarioDTO actualizarConfiguracion(Long usuarioId, ConfiguracionUsuarioDTO configuracionDTO) {
        ConfiguracionUsuario configuracion = configuracionRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> crearConfiguracionPorDefecto(usuarioId));

        // Actualizar campos
        configuracion.setRecordatorioDiarioActivo(configuracionDTO.getRecordatorioDiarioActivo());
        configuracion.setHoraRecordatorio(configuracionDTO.getHoraRecordatorio());
        configuracion.setTemaVisual(configuracionDTO.getTemaVisual());
        configuracion.setFuentePreferida(configuracionDTO.getFuentePreferida());
        configuracion.setMostrarUbicaciones(configuracionDTO.getMostrarUbicaciones());

        ConfiguracionUsuario configuracionActualizada = configuracionRepository.save(configuracion);

        log.info("Configuración actualizada para usuario: {}", usuarioId);

        return modelMapper.map(configuracionActualizada, ConfiguracionUsuarioDTO.class);
    }

    private ConfiguracionUsuario crearConfiguracionPorDefecto(Long usuarioId) {
        ConfiguracionUsuario configuracion = ConfiguracionUsuario.builder()
                .usuario(Usuario.builder().id(usuarioId).build())
                .recordatorioDiarioActivo(true)
                .horaRecordatorio(LocalTime.of(9, 0))
                .temaVisual("claro")
                .fuentePreferida("manuscrita")
                .mostrarUbicaciones(true)
                .build();

        return configuracionRepository.save(configuracion);
    }
}
