package com.cursus.service;

/**
 * Error del asistente IA: Ollama no está arrancado, el modelo no está descargado o la respuesta falla.
 * Su mensaje está pensado para mostrarlo tal cual al usuario.
 */
public class AsistenteException extends Exception {

    /**
     * Crea el error con un mensaje para el usuario.
     *
     * @param mensaje explicación del problema y de cómo resolverlo
     * @param causa   error original, o {@code null}
     */
    public AsistenteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
