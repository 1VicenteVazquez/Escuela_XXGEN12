package com.vicente.escuela.utils;

import com.vicente.escuela.exceptions.DatoInvalidoException;

public class ValidacionUtils {

    public static void validarRequerido(Object objeto, String mensaje) {
        if (objeto == null)
            throw new DatoInvalidoException(mensaje);
    }
}
