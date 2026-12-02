package com.vicente.escuela.repositories;

import com.vicente.escuela.entities.Maestro;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaestroRepository extends JpaRepository<Maestro, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByTelefono(String telefono);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByTelefonoAndIdNot(String telefono, Long id);

//    @Override
//    @EntityGraph(attributePaths = {"grupos", "grupos.curso"})
//    List<Maestro> findAll();
//
//    @Override
//    @EntityGraph(attributePaths = {"grupos", "grupos.curso"})
//    Optional<Maestro> findById(Long id);
}
