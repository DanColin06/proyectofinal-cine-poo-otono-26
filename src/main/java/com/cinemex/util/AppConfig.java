package com.cinemex.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Lee el archivo config.properties de la raíz del proyecto.
 * Ahí están la contraseña de MySQL y la llave de TMDB, para no escribirlas
 * en el código ni subirlas a GitHub (config.properties está en .gitignore).
 */
public final class AppConfig {

    private static final String FILE_NAME = "config.properties";
    private static Properties properties;

    private AppConfig() {
    }

    public static String get(String key) {
        if (properties == null) {
            load();
        }
        String value = properties.getProperty(key);
        return value == null ? "" : value.trim();
    }

    private static void load() {
        properties = new Properties();
        Path path = Paths.get(FILE_NAME);
        try {
            if (Files.exists(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    properties.load(in);
                }
            } else {
                System.err.println("No se encontró " + path.toAbsolutePath()
                        + ". Copia config.example.properties como config.properties.");
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer " + FILE_NAME + ": " + e.getMessage());
        }
    }
}
