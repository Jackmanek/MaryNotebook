package com.marynotebook.MaryNotebook.repository;

import com.marynotebook.MaryNotebook.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByUsuarioIdOrderByNombre(Long userId);

    Optional<Categoria> findByUsuarioIdAndNombre(Long userId, String nombre);

    @Query("SELECT c.nombre, COUNT(r) as cantidad FROM Categoria c JOIN c.recuerdos r WHERE c.user.id = :userId GROUP BY c.nombre ORDER BY cantidad DESC")
    List<Object[]> findCategoriasConConteo(@Param("userId") Long userId);
}
