package com.marynotebook.MaryNotebook.repository;

import com.marynotebook.MaryNotebook.entity.EstadisticasUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstadisticasUsuarioRepository extends JpaRepository<EstadisticasUsuario, Long> {
    Optional<EstadisticasUsuario> findByUserId(Long userId);

}
