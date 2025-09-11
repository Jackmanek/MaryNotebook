package com.marynotebook.MaryNotebook.service;

import com.marynotebook.MaryNotebook.dto.CategoriaDTO;
import com.marynotebook.MaryNotebook.dto.EstadisticasDTO;
import com.marynotebook.MaryNotebook.entity.EstadisticasUsuario;
import com.marynotebook.MaryNotebook.entity.EstadoRecuerdo;
import com.marynotebook.MaryNotebook.entity.Recuerdo;
import com.marynotebook.MaryNotebook.repository.CategoriaRepository;
import com.marynotebook.MaryNotebook.repository.EstadisticasUsuarioRepository;
import com.marynotebook.MaryNotebook.repository.ImagenRecuerdoRepository;
import com.marynotebook.MaryNotebook.repository.RecuerdoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.support.CustomSQLErrorCodesTranslation;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class EstadisticasUsuarioService {

    private final EstadisticasUsuarioRepository estadisticasRepository;
    private final RecuerdoRepository recuerdoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ImagenRecuerdoRepository imagenRepository;

    public EstadisticasUsuarioService(EstadisticasUsuarioRepository estadisticasRepository,
                                      RecuerdoRepository recuerdoRepository,
                                      CategoriaRepository categoriaRepository,
                                      ImagenRecuerdoRepository imagenRepository) {
        this.estadisticasRepository = estadisticasRepository;
        this.recuerdoRepository = recuerdoRepository;
        this.categoriaRepository = categoriaRepository;
        this.imagenRepository = imagenRepository;
    }

    /**
     * Obtener estadísticas completas del usuario
     */
    @Transactional
    public EstadisticasDTO obtenerEstadisticas(Long usuarioId) {
        Optional<EstadisticasUsuario> estadisticas = estadisticasRepository.findByUsuarioId(usuarioId);

        if (estadisticas.isEmpty()) {
            // Crear estadísticas iniciales
            return calcularEstadisticasCompletas(usuarioId);
        }

        EstadisticasUsuario stats = estadisticas.get();

        return EstadisticasDTO.builder()
                .totalRecuerdos(stats.getTotalRecuerdos())
                .totalImagenes(stats.getTotalImagenes())
                .primerRecuerdo(stats.getPrimerRecuerdo())
                .ultimoRecuerdo(stats.getUltimoRecuerdo())
                .categoriaMasUsada(stats.getCategoriaMasUsada())
                .recuerzosPorMes(calcularRecuerdosPorMes(usuarioId))
                .categoriasConConteo(obtenerCategoriasConConteo(usuarioId))
                .build();
    }

    /**
     * Actualizar estadísticas cuando se crea un nuevo recuerdo
     */
    public void actualizarEstadisticasNuevoRecuerdo(Long usuarioId, Recuerdo recuerdo) {
        EstadisticasUsuario estadisticas = estadisticasRepository.findByUsuarioId(usuarioId)
                .orElseGet(() -> crearEstadisticasIniciales(usuarioId));

        estadisticas.setTotalRecuerdos(estadisticas.getTotalRecuerdos() + 1);
        estadisticas.setUltimoRecuerdo(recuerdo.getFechaRecuerdo());

        if (estadisticas.getPrimerRecuerdo() == null ||
                recuerdo.getFechaRecuerdo().isBefore(estadisticas.getPrimerRecuerdo())) {
            estadisticas.setPrimerRecuerdo(recuerdo.getFechaRecuerdo());
        }

        estadisticasRepository.save(estadisticas);
    }

    /**
     * Actualizar estadísticas cuando se elimina un recuerdo
     */
    public void actualizarEstadisticasRecuerdoEliminado(Long usuarioId) {
        EstadisticasUsuario estadisticas = estadisticasRepository.findByUsuarioId(usuarioId)
                .orElse(null);

        if (estadisticas != null && estadisticas.getTotalRecuerdos() > 0) {
            estadisticas.setTotalRecuerdos(estadisticas.getTotalRecuerdos() - 1);
            estadisticasRepository.save(estadisticas);
        }
    }

    private EstadisticasDTO calcularEstadisticasCompletas(Long usuarioId) {
        List<Recuerdo> todosRecuerdos = recuerdoRepository.findByUsuarioIdAndEstadoOrderByFechaCreacionDesc(usuarioId, EstadoRecuerdo.ACTIVO);

        if (todosRecuerdos.isEmpty()) {
            return EstadisticasDTO.builder()
                    .totalRecuerdos(0)
                    .totalImagenes(0)
                    .recuerzosPorMes(new HashMap<>())
                    .categoriasConConteo(new ArrayList<>())
                    .build();
        }

        // Crear estadísticas en BD
        EstadisticasUsuario nuevasEstadisticas = crearEstadisticasIniciales(usuarioId);
        nuevasEstadisticas.setTotalRecuerdos(todosRecuerdos.size());
        nuevasEstadisticas.setPrimerRecuerdo(todosRecuerdos.get(todosRecuerdos.size() - 1).getFechaRecuerdo());
        nuevasEstadisticas.setUltimoRecuerdo(todosRecuerdos.get(0).getFechaRecuerdo());

        estadisticasRepository.save(nuevasEstadisticas);

        return EstadisticasDTO.builder()
                .totalRecuerdos(todosRecuerdos.size())
                .totalImagenes(calcularTotalImagenes(CustomSQLErrorCodesTranslationId))
                .primerRecuerdo(nuevasEstadisticas.getPrimerRecuerdo())
                .ultimoRecuerdo(nuevasEstadisticas.getUltimoRecuerdo())
                .categoriaMasUsada(calcularCategoriaMasUsada(usuarioId))
                .recuerzosPorMes(calcularRecuerdosPorMes(usuarioId))
                .categoriasConConteo(obtenerCategoriasConConteo(usuarioId))
                .build();
    }

    private EstadisticasUsuario crearEstadisticasIniciales(Long userId) {
        return EstadisticasUsuario.builder()
                .usuario(Usuario.builder().id(usuarioId).build())
                .totalRecuerdos(0)
                .totalImagenes(0)
                .build();
    }

    private Integer calcularTotalImagenes(Long usuarioId) {
        List<Recuerdo> recuerdos = recuerdoRepository.findByUsuarioIdAndEstadoOrderByFechaCreacionDesc(usuarioId, EstadoRecuerdo.ACTIVO);
        return recuerdos.stream()
                .mapToInt(r -> r.getImagenes().size())
                .sum();
    }

    private String calcularCategoriaMasUsada(Long usuarioId) {
        List<Object[]> categoriasConConteo = categoriaRepository.findCategoriasConConteo(usuarioId);

        if (categoriasConConteo.isEmpty()) {
            return null;
        }

        return (String) categoriasConConteo.get(0)[0];
    }

    private Map<String, Integer> calcularRecuerdosPorMes(Long usuarioId) {
        List<Recuerdo> recuerdos = recuerdoRepository.findByUsuarioIdAndEstadoOrderByFechaCreacionDesc(usuarioId, EstadoRecuerdo.ACTIVO);

        return recuerdos.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getFechaRecuerdo().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
                ));
    }

    private List<CategoriaDTO> obtenerCategoriasConConteo(Long usuarioId) {
        List<Object[]> resultados = categoriaRepository.findCategoriasConConteo(usuarioId);

        return resultados.stream()
                .map(resultado -> CategoriaDTO.builder()
                        .nombre((String) resultado[0])
                        .cantidadRecuerdos(((Long) resultado[1]).intValue())
            .build())
            .collect(Collectors.toList());
    }


}