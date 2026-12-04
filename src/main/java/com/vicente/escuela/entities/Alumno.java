package com.vicente.escuela.entities;

import com.vicente.escuela.utils.StringCustomUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "ALUMNOS")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ALUMNO"
    )
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EMAIL", length = 100, nullable = false, unique = true)
    private String email;

    @Column(name = "MATRICULA", length = 10, nullable = false, unique = true)
    private String matricula;

    @Column(name = "FECHA_INGRESO", nullable = false)
    private LocalDate fechaIngreso;

    @Builder.Default
    @OneToMany(mappedBy = "alumno", fetch = FetchType.LAZY)
    private List<Inscripcion> inscripciones = new ArrayList<>();




    public String obtenerNombreCompleto() {
        return String.join(
                " ",
                this.getNombre(),
                this.getApellidoPaterno(),
                this.getApellidoMaterno());
    }
    public BigDecimal calcularPromedio(){

        List<BigDecimal> calificaciones = inscripciones.stream()
                .map(Inscripcion::getCalificacion)
                .filter(Objects::nonNull)
                .map(Calificacion::getCalificacion)
                .filter(Objects::nonNull).toList();

        if(calificaciones.isEmpty())
            return BigDecimal.ZERO;

        BigDecimal suma = calificaciones.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return suma.divide(BigDecimal.valueOf(calificaciones.size()),
                2,
                RoundingMode.HALF_UP);
    }

    public static void validarDatos(
            String nombre, String apellidoPaterno
            ,       String apellidoMaterno) {

        StringCustomUtils.validarTamanio(nombre, 1, 50, "El nombre debe tener entre 1 y 50");

        StringCustomUtils.validarTamanio(apellidoPaterno, 1,50, "El apellido debe tener entre 1 y 50 caracteres");

        StringCustomUtils.validarTamanio(apellidoMaterno, 1, 50, "El apellido debe tener entre 1 y 50 caracteres");

    }
    public void asignarDatosAcademicos(String email, String matricula){

        StringCustomUtils.validarTamanio(email,1 , 100,
                "El email es requerido y debe tener entre 1 y 100 caracteres");

        StringCustomUtils.validarTamanio(matricula, 10, 10,
                "La matricula es requerido y debe tener exactamente 10 caracteres");

        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.matricula = matricula.trim();
    }

    public boolean cambioEnDatos(String nombre, String apellidoPaterno, String apellidoMaterno){

        validarDatos(nombre,apellidoPaterno,apellidoMaterno);

        asignarDatosAcademicos(email, matricula);
        return !this.nombre.equals(nombre) ||
                !this.apellidoPaterno.equals(apellidoPaterno) ||
                !this.apellidoMaterno.equals(apellidoMaterno);

    }

    public static  Alumno crear(String nombre, String apellidoPaterno, String apellidoMaterno){

        validarDatos(nombre, apellidoPaterno,apellidoMaterno);

        return Alumno.builder()
                .nombre(nombre.trim())
                .apellidoPaterno(apellidoPaterno.trim())
                .apellidoMaterno(apellidoMaterno.trim())
                .fechaIngreso(LocalDate.now())
                .build();
    }

    public void actualizar(String nombre, String apellidoPaterno, String apellidoMaterno,
                           String email, String matricula) {

        validarDatos(nombre, apellidoPaterno, apellidoMaterno);

        asignarDatosAcademicos(email, matricula);

        this.nombre = nombre.trim();
        this.apellidoPaterno = apellidoPaterno.trim();
        this.apellidoMaterno = apellidoMaterno.trim();

    }
}
