package com.vicente.escuela.repositories;

import com.vicente.escuela.entities.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    boolean existsByAlumnoIdAndGrupoId(Long idAlumno, Long idGrupo);

    boolean existsByAlumnoId(Long idAlumno);

    boolean existsByGrupo_Id(Long idGrupo);

    boolean existsByAlumnoIdAndGrupoIdAndIdNot(
            Long alumnoId,
            Long grupoId,
            Long id);
}
