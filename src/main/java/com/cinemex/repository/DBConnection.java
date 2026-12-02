package com.cinemex.repository;

import com.cinemex.util.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
