package com.vicente.escuela.utils;

import com.vicente.escuela.exceptions.RecursoNoEncontradoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;

@Slf4j
public final class ServiceUtils {

    private ServiceUtils() {
    }

    public static <E, ID> E obtenerEntidadOExcepcion(
            JpaRepository<E, ID> repository, ID id, Class<E> clase) {
        String nombreEntidad = clase.getSimpleName();
        log.info("Buscando {} con id: {}", nombreEntidad, id);

        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        nombreEntidad + " no encontrado con id: " + id));
    }

}
