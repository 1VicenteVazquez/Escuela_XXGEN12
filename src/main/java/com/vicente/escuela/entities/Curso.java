package com.vicente.escuela.entities;


import com.vicente.escuela.exceptions.DatoInvalidoException;
import com.vicente.escuela.utils.StringCustomUtils;
import com.vicente.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CURSOS")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Curso {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CURSO")
    private Long id;

    @Column(name = "NOMBRE", length = 100, nullable = false)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 200)
    private String descripcion;

    @Column(name = "CREDITOS", precision = 2, scale = 0, nullable = false)
    private Integer creditos;

    @Builder.Default
    @OneToMany(mappedBy = "curso", fetch = FetchType.LAZY)
    private List<Grupo> grupos = new ArrayList<>();

    private static final int MAX_DESCRIPCION = 200;

    public static Curso crear(String nombre, String descripcion, Integer creditos) {
        validarDatos(nombre, descripcion, creditos);

        return Curso.builder()
                .nombre(nombre.trim())
                .descripcion((descripcion))
                .creditos(creditos)
                .build();
    }

    public void actualizar(String nombre, String descripcion, Integer creditos) {
        validarDatos(nombre, descripcion, creditos);

        this.nombre = nombre.trim();
        this.descripcion = (descripcion);
        this.creditos = creditos;
    }

    private static void validarDatos(String nombre, String descripcion, Integer creditos) {
        StringCustomUtils.validarTamanio(nombre, 3, 100,
                "El nombre del curso debe contener entre 3 y 100 caracteres");
        validarDescripcion(descripcion);

        if (creditos == null || creditos < 1 || creditos > 99) {
            throw new DatoInvalidoException(
                    "Los créditos son requeridos y deben estar entre 1 y 99");
        }
    }

    // La descripción es opcional: si viene, no puede exceder el máximo
    private static void validarDescripcion(String descripcion) {
        if (descripcion != null && descripcion.trim().length() > MAX_DESCRIPCION)
            throw new DatoInvalidoException(
                    "La descripción no puede exceder " + MAX_DESCRIPCION + " caracteres");
    }

    // Vacía se guarda como null
    private static String limpiarDescripcion(String descripcion) {
        return descripcion == null || descripcion.isBlank() ? null : descripcion.trim();
    }
}

