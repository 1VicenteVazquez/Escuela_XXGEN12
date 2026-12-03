package com.vicente.escuela.entities;

import com.vicente.escuela.utils.StringCustomUtils;
import com.vicente.escuela.utils.ValidacionUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GRUPOS", uniqueConstraints = @UniqueConstraint(
        name = "GRUPO_CU_MA_AU_PE_UK",
        columnNames = {"ID_CURSO", "ID_MAESTRO", "ID_AULA", "PERIODO"})
)


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Grupo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_GRUPO")
    private Long id;

    @Column(name = "PERIODO", length = 20, nullable = false)
    private String periodo;


    //--------------
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CURSO", nullable = false)
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_MAESTRO", nullable = false)
    private Maestro maestro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_AULA", nullable = false)
    private Aula aula;
//----------------------------------------------------------------
    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Horario> horarios = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "grupo", fetch = FetchType.LAZY)
    private List<Inscripcion> inscripciones = new ArrayList<>();


    //-----------------------------------------------------------------
    public static Grupo crear(String periodo, Curso curso, Maestro maestro, Aula aula) {
        validarDatos(periodo, curso, maestro, aula);

        return Grupo.builder()
                .periodo(periodo.trim())
                .curso(curso)
                .maestro(maestro)
                .aula(aula)
                .build();
    }

    public void actualizar(String periodo, Curso curso, Maestro maestro, Aula aula) {
        validarDatos(periodo, curso, maestro, aula);

        this.periodo = periodo.trim();
        this.curso = curso;
        this.maestro = maestro;
        this.aula = aula;
    }

    private static void validarDatos(String periodo, Curso curso, Maestro maestro, Aula aula) {
        StringCustomUtils.validarTamanio(periodo, 1, 20,
                "El periodo debe contener entre 1 y 20 caracteres");
        ValidacionUtils.validarRequerido(curso, "El curso es requerido");
        ValidacionUtils.validarRequerido(maestro, "El maestro es requerido");
        ValidacionUtils.validarRequerido(aula, "El aula es requerida");
    }
}
