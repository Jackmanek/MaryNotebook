package com.marynotebook.MaryNotebook.service;

import com.marynotebook.MaryNotebook.dto.CategoriaDTO;
import com.marynotebook.MaryNotebook.entity.Categoria;
import com.marynotebook.MaryNotebook.repository.CategoriaRepository;
import jakarta.transaction.Transactional;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import com.marynotebook.MaryNotebook.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ModelMapper modelMapper;

    public CategoriaService(CategoriaRepository categoriaRepository, ModelMapper modelMapper) {
        this.categoriaRepository = categoriaRepository;
        this.modelMapper = modelMapper;
    }

    /**
     * Obtener todas las categorías del usuario
     */
    @Transactional
    public List<CategoriaDTO> obtenerCategorias(Long userId) {
        List<Categoria> categorias = categoriaRepository.findByUsuarioIdOrderByNombre(userId);

        return categorias.stream()
                .map(categoria -> modelMapper.map(categoria, CategoriaDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * Crear nueva categoría
     */
    public CategoriaDTO crearCategoria(Long userId, CategoriaDTO categoriaDTO) {
        // Verificar que no existe una categoría con el mismo nombre
        Optional<Categoria> categoriaExistente = categoriaRepository.findByUsuarioIdAndNombre(userId, categoriaDTO.getNombre());
        if (categoriaExistente.isPresent()) {
            throw new IllegalArgumentException("Ya existe una categoría con este nombre");
        }

        Categoria categoria = Categoria.builder()
                .nombre(categoriaDTO.getNombre())
                .color(categoriaDTO.getColor())
                .icono(categoriaDTO.getIcono())
                .usuario(User.builder().id(usuarioId).build())
                .build();

        Categoria categoriaGuardada = categoriaRepository.save(categoria);
        return modelMapper.map(categoriaGuardada, CategoriaDTO.class);
    }

    /**
     * Obtener estadísticas de categorías
     */
    @Transactional
    public List<CategoriaDTO> obtenerCategoriasConConteo(Long usuarioId) {
        List<Object[]> resultados = categoriaRepository.findCategoriasConConteo(usuarioId);

        return resultados.stream()
                .map(resultado -> CategoriaDTO.builder()
                        .nombre((String) resultado[0])
                        .cantidadRecuerdos(((Long) resultado[1]).intValue())
                        .build())
                .collect(Collectors.toList());
    }
}