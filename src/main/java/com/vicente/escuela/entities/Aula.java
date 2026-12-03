package com.vicente.escuela.entities;

import com.vicente.escuela.exceptions.DatoInvalidoException;
import com.vicente.escuela.utils.StringCustomUtils;
import com.vicente.escuela.utils.ValoresNumericosUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.OneToMany;
import jakarta.persistence.FetchType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "AULAS")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_AULA")
    private Long id;

    @Column(name = "NOMBRE", length = 30, nullable = false, unique = true)
    private String nombre;

    @Column(name = "CAPACIDAD", precision = 4, scale = 0, nullable = false)
    private Integer capacidad;

    @Builder.Default
    @OneToMany(mappedBy = "aula", fetch = FetchType.LAZY)
    private List<Grupo> grupos = new ArrayList<>();



    public static Aula crear(String nombre, Integer capacidad) {
        validarDatos(nombre, capacidad);

        return Aula.builder()
                .nombre(nombre.trim())
                .capacidad(capacidad)
                .build();
    }

    public void actualizar(String nombre, Integer capacidad) {
        validarDatos(nombre, capacidad);

        this.nombre = nombre.trim();
        this.capacidad = capacidad;
    }

    private static void validarDatos(String nombre, Integer capacidad) {
        StringCustomUtils.validarTamanio(nombre, 2, 30,
                "El nombre del aula debe contener entre 2 y 30 caracteres");

        if (capacidad == null || capacidad < 1 || capacidad > 9999) {
            throw new DatoInvalidoException(
                    "La capacidad es requerida y debe estar entre 1 y 9999");

        }

//    private static void validarDatos(String nombre, Integer capacidad) {
//        StringCustomUtils.validarTamanio(nombre, 2, 30,
//                "El nombre del aula debe contener entre 2 y 30 caracteres");
//        ValoresNumericosUtils.validarEnteroEnRango(capacidad, 1, 9999,
//                "La capacidad es requerida y debe estar entre 1 y 9999");
//    }



}}
