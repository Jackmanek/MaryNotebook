package com.marynotebook.MaryNotebook.repository;

import com.marynotebook.MaryNotebook.entity.Categoria;
import com.marynotebook.MaryNotebook.entity.EstadoRecuerdo;
import com.marynotebook.MaryNotebook.entity.Recuerdo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecuerdoRepository extends JpaRepository<Recuerdo, Long> {
    List<Recuerdo> findByUsuarioIdAndEstadoOrderByFechaCreacionDesc(Long userId, EstadoRecuerdo estado);

    List<Recuerdo> findByUsuarioIdAndCategoriasContainingOrderByFechaCreacionDesc(Long userId, Categoria categoria);

    @Query("SELECT r FROM Recuerdo r WHERE r.user.id = :userId AND r.estado = 'ACTIVO' ORDER BY r.fechaCreacion DESC")
    List<Recuerdo> findUltimoRecuerdo(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT r FROM Recuerdo r WHERE r.user.id = :userId AND r.estado = 'ACTIVO' ORDER BY FUNCTION('RANDOM')")
    List<Recuerdo> findRecuerdosAleatorios(@Param("userId") Long userId, Pageable pageable);

    List<Recuerdo> findByUsuarioIdAndEsFavoritoTrueOrderByFechaCreacionDesc(Long userId);

    List<Recuerdo> findByUsuarioIdAndFechaRecuerdoBetweenOrderByFechaRecuerdo(Long userId, LocalDate inicio, LocalDate fin);
}
