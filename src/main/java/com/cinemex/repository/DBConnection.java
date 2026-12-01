package com.cinemex.repository;

import com.cinemex.util.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión a MySQL (igual que en el ejemplo de clase), pero los datos se leen
 * de config.properties en lugar de escribirlos en el código.
 * Cada repositorio abre la conexión con try-with-resources para que se cierre sola.
 */
public class DBConnection {

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = AppConfig.get("db.url");
        String user = AppConfig.get("db.user");
        String password = AppConfig.get("db.password");
        if (url.isEmpty()) {
            throw new SQLException("Falta db.url en config.properties");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
