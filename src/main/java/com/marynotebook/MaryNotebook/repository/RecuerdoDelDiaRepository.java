package com.marynotebook.MaryNotebook.repository;

import com.marynotebook.MaryNotebook.entity.RecuerdoDelDia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecuerdoDelDiaRepository extends JpaRepository<RecuerdoDelDia, Long> {
    Optional<RecuerdoDelDia> findByUsuarioIdAndFechaMostrado(Long userId, LocalDate fecha);

    List<RecuerdoDelDia> findByUsuarioIdAndFechaMostradoBetween(Long userId, LocalDate inicio, LocalDate fin);

    List<Long> findRecuerdoIdsByUsuarioIdAndFechaMostradoBetween(Long userId, LocalDate inicio, LocalDate fin);
}
