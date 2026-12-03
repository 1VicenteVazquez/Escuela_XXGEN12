package com.vicente.escuela.entities;

import com.vicente.escuela.enums.DiaSemana;
import com.vicente.escuela.exceptions.DatoInvalidoException;
import com.vicente.escuela.utils.StringCustomUtils;
import com.vicente.escuela.utils.ValidacionUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "HORARIOS")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Horario {

    private static final String PATRON_HORA = "([01][0-9]|2[0-3]):[0-5][0-9]";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HORARIO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_GRUPO", nullable = false)
    private Grupo grupo;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIA", length = 15, nullable = false)
    private DiaSemana dia;

    @Column(name = "HORA_INICIO", length = 5, nullable = false)
    private String horaInicio;

    @Column(name = "HORA_FIN", length = 5, nullable = false)
    private String horaFin;



    public static Horario crear(Grupo grupo, DiaSemana dia, String horaInicio, String horaFin) {
        validarDatos(grupo, dia, horaInicio, horaFin);

        return Horario.builder()
                .grupo(grupo)
                .dia(dia)
                .horaInicio(horaInicio.trim())
                .horaFin(horaFin.trim())
                .build();
    }

    public void actualizar(Grupo grupo, DiaSemana dia, String horaInicio, String horaFin) {
        validarDatos(grupo, dia, horaInicio, horaFin);

        this.grupo = grupo;
        this.dia = dia;
        this.horaInicio = horaInicio.trim();
        this.horaFin = horaFin.trim();
    }

    public String descripcionHorario() {
        return dia.getDescripcion() + " " + horaInicio + " - " + horaFin;
    }

    private static void validarDatos(Grupo grupo, DiaSemana dia, String horaInicio, String horaFin) {
        ValidacionUtils.validarRequerido(grupo, "El grupo es requerido");
        ValidacionUtils.validarRequerido(dia, "El día es requerido");
        StringCustomUtils.validarPatron(horaInicio, PATRON_HORA,
                "La hora de inicio debe tener el formato HH:mm (ej. 08:30)");
        StringCustomUtils.validarPatron(horaFin, PATRON_HORA,
                "La hora de fin debe tener el formato HH:mm (ej. 10:00)");
        validarRangoHoras(horaInicio, horaFin);
    }

    private static void validarRangoHoras(String horaInicio, String horaFin) {
        if (!LocalTime.parse(horaFin.trim()).isAfter(LocalTime.parse(horaInicio.trim())))
            throw new DatoInvalidoException("La hora de fin debe ser posterior a la hora de inicio");
    }
}
