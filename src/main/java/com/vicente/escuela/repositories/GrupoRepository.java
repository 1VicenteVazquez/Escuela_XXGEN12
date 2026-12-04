package com.vicente.escuela.repositories;

import com.vicente.escuela.entities.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    boolean existsByCurso_IdAndMaestro_IdAndAula_IdAndPeriodo(
            Long idCurso,
            Long idMaestro,
            Long idAula,
            String periodo);

    boolean existsByCurso_IdAndMaestro_IdAndAula_IdAndPeriodoAndIdNot(
            Long idCurso,
            Long idMaestro,
            Long idAula,
            String periodo,
            Long idGrupo);

    boolean existsByMaestroId(Long idMaestro);

    boolean existsByAulaId(long idAula);

    boolean existsByCurso_Id(Long idCurso);
}
