package com.vicente.escuela.repositories;

import com.vicente.escuela.entities.Horario;
import com.vicente.escuela.enums.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    boolean existsByGrupo_Id(Long idGrupo);

//     SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
//Cuenta cuántos registros de la entidad Horario cumplen con las condiciones

//    HERE h.grupo.id = :idGrupo
//    Filtra para buscar únicamente entre los horarios que ya pertenecen a ese grupo en específico

//   AND h.dia = :dia
//    Verifica que la coincidencia ocurra exactamente el mismo día de la semana

//    AND h.horaInicio < :horaFin AND h.horaFin > :horaInicio
//    Es la fórmula estándar para detectar intersección de rangos de tiempo



//    aseguras de que el Grupo A no tenga matemáticas y física al mismo tiempo
    @Query("""
            SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
            FROM Horario h
            WHERE h.grupo.id = :idGrupo
              AND h.dia = :dia
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
              AND (:idHorario IS NULL OR h.id <> :idHorario)
            """)

    boolean existeTraslapeEnGrupo(
            @Param("idGrupo") Long idGrupo,
            @Param("dia") DiaSemana dia,
            @Param("horaInicio") String horaInicio,
            @Param("horaFin") String horaFin,
            @Param("idHorario") Long idHorario);




    //    SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
//    Cuenta cuántos registros de la entidad Horario cumplen con las condiciones.
//
//    WHERE h.grupo.aula.id = :idAula AND h.grupo.periodo = :periodo
//    Filtra para buscar únicamente en el mismo salón (:idAula) y dentro del mismo periodo

//    AND h.grupo.id <> :idGrupo
//    Ignora los horarios que pertenecen al mismo grupo que se está evaluando

//    AND h.dia = :dia
//    Verifica que sea exactamente el mismo día de la semana (ej. Lunes).

//    ND h.horaInicio < :horaFin AND h.horaFin > :horaInicio
//    Fórmula para detectar intersección de rangos de tiempo. Detecta si el horario nuevo se cruza parcial o totalmente con uno existente

    //    • AND (:idHorario IS NULL OR h.id <> :idHorario)
//    Sirve para reutilizar la misma consulta tanto al crear como al editar un horario:
//            • Si estás creando uno nuevo (:idHorario es null), evalúa todos los registros.
//            • Si estás editando uno existente (:idHorario tiene un ID), excluye ese mismo registro de la búsqueda


//    seguras de que el Salón 101 no tenga al Grupo A y al Grupo B metidos ahí a la misma hora.
    @Query("""
            SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
            FROM Horario h
            WHERE h.grupo.aula.id = :idAula
              AND h.grupo.periodo = :periodo
              AND h.grupo.id <> :idGrupo
              AND h.dia = :dia
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
              AND (:idHorario IS NULL OR h.id <> :idHorario)
            """)
    boolean existeTraslapeEnAula(
            @Param("idAula") Long idAula,
            @Param("periodo") String periodo,
            @Param("idGrupo") Long idGrupo,
            @Param("dia") DiaSemana dia,
            @Param("horaInicio") String horaInicio,
            @Param("horaFin") String horaFin,
            @Param("idHorario") Long idHorario);
}

