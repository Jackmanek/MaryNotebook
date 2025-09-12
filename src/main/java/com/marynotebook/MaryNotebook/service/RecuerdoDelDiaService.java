package com.marynotebook.MaryNotebook.service;

import com.marynotebook.MaryNotebook.dto.RecuerdoDTO;
import com.marynotebook.MaryNotebook.dto.RecuerdoDelDiaDTO;
import com.marynotebook.MaryNotebook.entity.ConfiguracionUsuario;
import com.marynotebook.MaryNotebook.entity.Recuerdo;
import com.marynotebook.MaryNotebook.entity.RecuerdoDelDia;
import com.marynotebook.MaryNotebook.entity.User;
import com.marynotebook.MaryNotebook.repository.ConfiguracionUsuarioRepository;
import com.marynotebook.MaryNotebook.repository.RecuerdoDelDiaRepository;
import com.marynotebook.MaryNotebook.repository.RecuerdoRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@Slf4j
public class RecuerdoDelDiaService {

    private final RecuerdoRepository recuerdoRepository;
    private final RecuerdoDelDiaRepository recuerdoDelDiaRepository;
    private final ConfiguracionUsuarioRepository configuracionRepository;
    private final RecuerdoService recuerdoService;

    private final List<String> mensajesMotivacionales = Arrays.asList(
            "Un hermoso recuerdo para alegrar tu día ✨",
            "Reviviendo momentos especiales 💫",
            "Este recuerdo te trajo muchas sonrisas 😊",
            "Un tesoro de tu pasado 💎",
            "Momentos como estos son eternos 🌟"
    );

    public RecuerdoDelDiaService(RecuerdoRepository recuerdoRepository,
                                 RecuerdoDelDiaRepository recuerdoDelDiaRepository,
                                 ConfiguracionUsuarioRepository configuracionRepository,
                                 RecuerdoService recuerdoService) {
        this.recuerdoRepository = recuerdoRepository;
        this.recuerdoDelDiaRepository = recuerdoDelDiaRepository;
        this.configuracionRepository = configuracionRepository;
        this.recuerdoService = recuerdoService;
    }

    /**
     * Obtener el recuerdo del día para un usuario
     */
    @Transactional(readOnly = true)
    public Optional<RecuerdoDelDiaDTO> obtenerRecuerdoDelDia(Long userId) {
        LocalDate hoy = LocalDate.now();

        // Verificar si ya existe un recuerdo para hoy
        Optional<RecuerdoDelDia> recuerdoExistente = recuerdoDelDiaRepository.findByUsuarioIdAndFechaMostrado(userId, hoy);

        if (recuerdoExistente.isPresent()) {
            return Optional.of(convertirADTO(recuerdoExistente.get()));
        }

        // Verificar si el usuario tiene la funcionalidad activada
        Optional<ConfiguracionUsuario> configuracion = configuracionRepository.findByUserId(userId);
        if (configuracion.isPresent() && !configuracion.get().getRecordatorioDiarioActivo()) {
            return Optional.empty();
        }

        // Generar nuevo recuerdo del día
        return generarNuevoRecuerdoDelDia(userId, hoy);
    }

    /**
     * Marcar el recuerdo del día como visto
     */
    public void marcarComoVisto(Long userId, LocalDate fecha) {
        Optional<RecuerdoDelDia> recuerdoDelDia = recuerdoDelDiaRepository.findByUsuarioIdAndFechaMostrado(userId, fecha);

        if (recuerdoDelDia.isPresent()) {
            RecuerdoDelDia recuerdo = recuerdoDelDia.get();
            recuerdo.setFueVisto(true);
            recuerdoDelDiaRepository.save(recuerdo);
        }
    }

    private Optional<RecuerdoDelDiaDTO> generarNuevoRecuerdoDelDia(Long usuarioId, LocalDate fecha) {
        // Obtener recuerdos ya mostrados en los últimos 30 días para evitar repeticiones
        LocalDate hace30Dias = fecha.minusDays(30);
        List<Long> recuerdosRecientes = recuerdoDelDiaRepository.findRecuerdoIdsByUsuarioIdAndFechaMostradoBetween(usuarioId, hace30Dias, fecha);

        // Obtener un recuerdo aleatorio que no haya sido mostrado recientemente
        List<Recuerdo> recuerdosDisponibles = recuerdoRepository.findRecuerdosAleatorios(usuarioId, PageRequest.of(0, 10));

        Optional<Recuerdo> recuerdoSeleccionado = recuerdosDisponibles.stream()
                .filter(r -> !recuerdosRecientes.contains(r.getId()))
                .findFirst();

        if (recuerdoSeleccionado.isEmpty()) {
            return Optional.empty();
        }

        // Crear registro de recuerdo del día
        RecuerdoDelDia nuevoRecuerdoDelDia = RecuerdoDelDia.builder()
                .user(User.builder().id(usuarioId).build())
                .recuerdo(recuerdoSeleccionado.get())
                .fechaMostrado(fecha)
                .fueVisto(false)
                .build();

        RecuerdoDelDia guardado = recuerdoDelDiaRepository.save(nuevoRecuerdoDelDia);
        return Optional.of(convertirADTO(guardado));
    }

    private RecuerdoDelDiaDTO convertirADTO(RecuerdoDelDia recuerdoDelDia) {
        RecuerdoDTO recuerdoDTO = recuerdoService.convertirADTO(recuerdoDelDia.getRecuerdo());
        String mensajeAleatorio = mensajesMotivacionales.get((int) (Math.random() * mensajesMotivacionales.size()));

        return RecuerdoDelDiaDTO.builder()
                .recuerdo(recuerdoDTO)
                .fechaMostrado(recuerdoDelDia.getFechaMostrado())
                .fueVisto(recuerdoDelDia.getFueVisto())
                .mensajeMotivacional(mensajeAleatorio)
                .build();
    }
}

