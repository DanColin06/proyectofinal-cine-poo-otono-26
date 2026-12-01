package com.cinemex.api;

/**
 * Error al consultar una API. El mensaje ya está escrito para mostrarlo
 * al usuario en una alerta (sin internet, llave inválida, sin resultados...).
 */
public class ApiException extends Exception {

    private static final long serialVersionUID = 1L;

    public ApiException(String message) {
        super(message);
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
