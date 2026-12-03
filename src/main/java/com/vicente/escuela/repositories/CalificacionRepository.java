package com.vicente.escuela.repositories;

import com.vicente.escuela.entities.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CalificacionRepository
        extends JpaRepository<Calificacion, Long> {

    boolean existsByInscripcionId(Long idInscripcion);

    boolean existsByInscripcion_IdAndIdNot(
            Long idInscripcion,
            Long idCalificacion);
}
