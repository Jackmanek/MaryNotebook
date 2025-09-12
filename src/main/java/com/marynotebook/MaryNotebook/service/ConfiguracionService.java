package com.marynotebook.MaryNotebook.service;

import com.marynotebook.MaryNotebook.dto.ConfiguracionUsuarioDTO;
import com.marynotebook.MaryNotebook.entity.ConfiguracionUsuario;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.ConfiguracionUsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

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
    public ConfiguracionUsuarioDTO obtenerConfiguracion(Long userId) {
        ConfiguracionUsuario configuracion = configuracionRepository.findByUserId(userId)
                .orElseGet(() -> crearConfiguracionPorDefecto(userId));

        return modelMapper.map(configuracion, ConfiguracionUsuarioDTO.class);
    }

    /**
     * Actualizar configuración del usuario
     */
    public ConfiguracionUsuarioDTO actualizarConfiguracion(Long userId, ConfiguracionUsuarioDTO configuracionDTO) {
        ConfiguracionUsuario configuracion = configuracionRepository.findByUserId(userId)
                .orElseGet(() -> crearConfiguracionPorDefecto(userId));

        // Actualizar campos
        configuracion.setRecordatorioDiarioActivo(configuracionDTO.getRecordatorioDiarioActivo());
        configuracion.setHoraRecordatorio(configuracionDTO.getHoraRecordatorio());
        configuracion.setTemaVisual(configuracionDTO.getTemaVisual());
        configuracion.setFuentePreferida(configuracionDTO.getFuentePreferida());
        configuracion.setMostrarUbicaciones(configuracionDTO.getMostrarUbicaciones());

        ConfiguracionUsuario configuracionActualizada = configuracionRepository.save(configuracion);

        log.info("Configuración actualizada para usuario: {}", userId);

        return modelMapper.map(configuracionActualizada, ConfiguracionUsuarioDTO.class);
    }

    private ConfiguracionUsuario crearConfiguracionPorDefecto(Long userId) {
        ConfiguracionUsuario configuracion = ConfiguracionUsuario.builder()
                .user(User.builder().id(userId).build())
                .recordatorioDiarioActivo(true)
                .horaRecordatorio(LocalTime.of(9, 0))
                .temaVisual("claro")
                .fuentePreferida("manuscrita")
                .mostrarUbicaciones(true)
                .build();

        return configuracionRepository.save(configuracion);
    }
}
