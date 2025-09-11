package com.marynotebook.MaryNotebook.service;

import com.marynotebook.MaryNotebook.dto.CategoriaDTO;
import com.marynotebook.MaryNotebook.dto.RecuerdoDTO;
import com.marynotebook.MaryNotebook.entity.Categoria;
import com.marynotebook.MaryNotebook.entity.EstadoRecuerdo;
import com.marynotebook.MaryNotebook.entity.Recuerdo;
import com.marynotebook.MaryNotebook.repository.CategoriaRepository;
import com.marynotebook.MaryNotebook.repository.ImagenRecuerdoRepository;
import com.marynotebook.MaryNotebook.repository.RecuerdoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@Slf4j
public class RecuerdoService {

    private final RecuerdoRepository recuerdoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ImagenRecuerdoRepository imagenRepository;
    private final EstadisticasUsuarioService estadisticasService;
    private final ModelMapper modelMapper;

    public RecuerdoService(RecuerdoRepository recuerdoRepository,
                           CategoriaRepository categoriaRepository,
                           ImagenRecuerdoRepository imagenRepository,
                           EstadisticasUsuarioService estadisticasService,
                           ModelMapper modelMapper) {
        this.recuerdoRepository = recuerdoRepository;
        this.categoriaRepository = categoriaRepository;
        this.imagenRepository = imagenRepository;
        this.estadisticasService = estadisticasService;
        this.modelMapper = modelMapper;
    }

    /**
     * Crear un nuevo recuerdo
     */
    public RecuerdoDTO crearRecuerdo(Long usuarioId, RecuerdoDTO recuerdoDTO) {
        log.info("Creando nuevo recuerdo para usuario: {}", usuarioId);

        Recuerdo recuerdo = modelMapper.map(recuerdoDTO, Recuerdo.class);
        recuerdo.setUser(User.builder().Id(usuarioId).build());
        recuerdo.setFechaCreacion(LocalDateTime.now());
        recuerdo.setEstado(EstadoRecuerdo.ACTIVO);

        // Procesar categorías
        if (recuerdoDTO.getCategorias() != null) {
            List<Categoria> categorias = procesarCategorias(usuarioId, recuerdoDTO.getCategorias());
            recuerdo.setCategorias(categorias);
        }

        Recuerdo recuerdoGuardado = recuerdoRepository.save(recuerdo);

        // Actualizar estadísticas
        estadisticasService.actualizarEstadisticasNuevoRecuerdo(usuarioId, recuerdoGuardado);

        return convertirADTO(recuerdoGuardado);
    }

    /**
     * Obtener el último recuerdo del usuario
     */
    @Transactional(readOnly = true)
    public Optional<RecuerdoDTO> obtenerUltimoRecuerdo(Long usuarioId) {
        List<Recuerdo> recuerdos = recuerdoRepository.findUltimoRecuerdo(usuarioId, PageRequest.of(0, 1));

        if (recuerdos.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(convertirADTO(recuerdos.get(0)));
    }

    /**
     * Obtener todos los recuerdos para la línea de tiempo
     */
    @Transactional(readOnly = true)
    public List<RecuerdoDTO> obtenerLineaTiempo(Long usuarioId) {
        List<Recuerdo> recuerdos = recuerdoRepository.findByUsuarioIdAndEstadoOrderByFechaCreacionDesc(usuarioId, EstadoRecuerdo.ACTIVO);

        return recuerdos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Filtrar recuerdos por categoría
     */
    @Transactional(readOnly = true)
    public List<RecuerdoDTO> obtenerRecuerdosPorCategoria(Long usuarioId, Long categoriaId) {
        Optional<Categoria> categoria = categoriaRepository.findById(categoriaId);

        if (categoria.isEmpty() || !categoria.get().getUsuario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("Categoría no encontrada o no pertenece al usuario");
        }

        List<Recuerdo> recuerdos = recuerdoRepository.findByUsuarioIdAndCategoriasContainingOrderByFechaCreacionDesc(usuarioId, categoria.get());

        return recuerdos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtener recuerdos favoritos
     */
    @Transactional(readOnly = true)
    public List<RecuerdoDTO> obtenerRecuerdosFavoritos(Long usuarioId) {
        List<Recuerdo> recuerdos = recuerdoRepository.findByUsuarioIdAndEsFavoritoTrueOrderByFechaCreacionDesc(usuarioId);

        return recuerdos.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Marcar/desmarcar como favorito
     */
    public RecuerdoDTO toggleFavorito(Long usuarioId, Long recuerdoId) {
        Recuerdo recuerdo = obtenerRecuerdoSeguro(usuarioId, recuerdoId);
        recuerdo.setEsFavorito(!recuerdo.getEsFavorito());

        Recuerdo recuerdoActualizado = recuerdoRepository.save(recuerdo);
        return convertirADTO(recuerdoActualizado);
    }

    /**
     * Actualizar recuerdo
     */
    public RecuerdoDTO actualizarRecuerdo(Long usuarioId, Long recuerdoId, RecuerdoDTO recuerdoDTO) {
        Recuerdo recuerdo = obtenerRecuerdoSeguro(usuarioId, recuerdoId);

        // Actualizar campos
        recuerdo.setTitulo(recuerdoDTO.getTitulo());
        recuerdo.setContenido(recuerdoDTO.getContenido());
        recuerdo.setFechaRecuerdo(recuerdoDTO.getFechaRecuerdo());
        recuerdo.setUbicacion(recuerdoDTO.getUbicacion());

        // Procesar categorías
        if (recuerdoDTO.getCategorias() != null) {
            List<Categoria> categorias = procesarCategorias(usuarioId, recuerdoDTO.getCategorias());
            recuerdo.setCategorias(categorias);
        }

        Recuerdo recuerdoActualizado = recuerdoRepository.save(recuerdo);
        return convertirADTO(recuerdoActualizado);
    }

    /**
     * Eliminar recuerdo (soft delete)
     */
    public void eliminarRecuerdo(Long usuarioId, Long recuerdoId) {
        Recuerdo recuerdo = obtenerRecuerdoSeguro(usuarioId, recuerdoId);
        recuerdo.setEstado(EstadoRecuerdo.ARCHIVADO);
        recuerdoRepository.save(recuerdo);

        // Actualizar estadísticas
        estadisticasService.actualizarEstadisticasRecuerdoEliminado(usuarioId);
    }

    // Métodos auxiliares
    private Recuerdo obtenerRecuerdoSeguro(Long usuarioId, Long recuerdoId) {
        Recuerdo recuerdo = recuerdoRepository.findById(recuerdoId)
                .orElseThrow(() -> new IllegalArgumentException("Recuerdo no encontrado"));

        if (!recuerdo.getUser().getId().equals(usuarioId)) {
            throw new IllegalArgumentException("Recuerdo no pertenece al usuario");
        }

        return recuerdo;
    }

    private List<Categoria> procesarCategorias(Long usuarioId, List<CategoriaDTO> categoriasDTO) {
        return categoriasDTO.stream()
                .map(dto -> {
                    if (dto.getId() != null) {
                        return categoriaRepository.findById(dto.getId())
                                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
                    } else {
                        // Crear nueva categoría
                        return categoriaRepository.findByUsuarioIdAndNombre(usuarioId, dto.getNombre())
                                .orElseGet(() -> {
                                    Categoria nuevaCategoria = Categoria.builder()
                                            .nombre(dto.getNombre())
                                            .color(dto.getColor())
                                            .icono(dto.getIcono())
                                            .usuario(Usuario.builder().id(usuarioId).build())
                                            .build();
                                    return categoriaRepository.save(nuevaCategoria);
                                });
                    }
                })
                .collect(Collectors.toList());
    }

    private RecuerdoDTO convertirADTO(Recuerdo recuerdo) {
        RecuerdoDTO dto = modelMapper.map(recuerdo, RecuerdoDTO.class);

        // Obtener imagen principal
        Optional<ImagenRecuerdo> imagenPrincipal = imagenRepository.findByRecuerdoIdAndEsPrincipalTrue(recuerdo.getId());
        if (imagenPrincipal.isPresent()) {
            dto.setImagenPrincipal(imagenPrincipal.get().getRutaArchivo());
        }

        return dto;
    }
}
