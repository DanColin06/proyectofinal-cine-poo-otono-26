package com.cinemex.util;

import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Ejecuta un trabajo lento (API o base de datos) en segundo plano con un
 * Task de JavaFX, para que la ventana NO se congele. Cuando termina,
 * onSuccess u onError se ejecutan de nuevo en el hilo de la interfaz,
 * donde sí se pueden modificar los controles.
 */
public final class BackgroundTask {

    private BackgroundTask() {
    }

    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            if (error != null) {
                error.printStackTrace();
            }
            onError.accept(error);
        });
        Thread thread = new Thread(task);
        thread.setDaemon(true);   // se cierra junto con la app
        thread.start();
    }

    /** Mensaje entendible para el usuario a partir de un error. */
    public static String friendlyMessage(Throwable error) {
        if (error == null) {
            return "Ocurrió un error desconocido.";
        }
        if (error instanceof java.sql.SQLException) {
            String msg = error.getMessage() == null ? "" : error.getMessage();
            if (msg.contains("Communications link failure") || msg.contains("Connection refused")) {
                return "No se pudo conectar con MySQL. Revisa que el contenedor de Docker esté encendido.";
            }
            if (msg.contains("Access denied")) {
                return "MySQL rechazó el usuario o la contraseña. Revisa config.properties.";
            }
            if (msg.contains("foreign key constraint")) {
                return "No se puede eliminar porque otros registros dependen de este "
                        + "(por ejemplo, una película con funciones o una función con boletos vendidos).";
            }
            if (msg.contains("Duplicate entry")) {
                return "Ya existe un registro con esos datos (por ejemplo, otra función en la misma sala y horario).";
            }
            return "Error de base de datos: " + msg;
        }
        return error.getMessage() == null ? error.toString() : error.getMessage();
    }
}
