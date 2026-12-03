package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import com.vicente.escuela.utils.ValidacionUtils;
import com.vicente.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "CALIFICACIONES")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CALIFICACION")
    private Long id;

    // Una inscripción tiene como máximo una calificación
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_INSCRIPCION", nullable = false, unique = true)
    private Inscripcion inscripcion;

    @Column(name = "CALIFICACION", precision = 3, scale = 1, nullable = false)
    private BigDecimal calificacion;

    @Column(name = "FECHA_REGISTRO", nullable = false)
    private LocalDate fechaRegistro = LocalDate.now();



    public static Calificacion crear(Inscripcion inscripcion, BigDecimal puntuacion) {
        ValidacionUtils.validarRequerido(inscripcion, "La inscripción es requerida");
        validarDatos(puntuacion);

        Calificacion calificacion = Calificacion.builder()
                .inscripcion(inscripcion)
                .calificacion(puntuacion)
                .fechaRegistro(LocalDate.now())
                .build();
        inscripcion.asignarCalificacion(calificacion);
        return calificacion;
    }

    public void actualizar(Inscripcion inscripcion, BigDecimal puntuacion) {
        ValidacionUtils.validarRequerido(inscripcion, "La inscripción es requerida");
        validarDatos(puntuacion);

        this.inscripcion.asignarCalificacion(null);
        this.inscripcion = inscripcion;
        inscripcion.asignarCalificacion(this);
        this.calificacion = puntuacion;
    }

    private static void validarDatos(BigDecimal nota) {
        if (nota == null || nota.compareTo(BigDecimal.ZERO) < 0
                || nota.compareTo(BigDecimal.TEN) > 0) {
            throw new DatoInvalidoException(
                    "La calificación es requerida y debe estar entre 0 y 10");
        }
    }
//    private static void validarDatos(BigDecimal nota) {
//        ValoresNumericosUtils.validarBigDecimalEnRango(nota, BigDecimal.ZERO, BigDecimal.TEN,
//                "La calificación es requerida y debe estar entre 0 y 10"  );
//    }
}
