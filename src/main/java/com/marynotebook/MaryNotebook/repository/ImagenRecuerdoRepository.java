package com.marynotebook.MaryNotebook.repository;

import com.marynotebook.MaryNotebook.entity.ImagenRecuerdo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImagenRecuerdoRepository extends JpaRepository<ImagenRecuerdo, Long> {
    List<ImagenRecuerdo> findByRecuerdoIdOrderByOrdenVisualizacion(Long recuerdoId);

    Optional<ImagenRecuerdo> findByRecuerdoIdAndEsPrincipalTrue(Long recuerdoId);
}
