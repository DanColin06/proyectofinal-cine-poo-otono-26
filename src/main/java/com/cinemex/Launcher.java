package com.cinemex;

/**
 * Sirve para ejecutar la app con el botón "Run" de VS Code o IntelliJ.
 * (Si se ejecuta directo una clase que extiende Application sin módulos,
 * Java muestra "JavaFX runtime components are missing").
 */
public class Launcher {

    public static void main(String[] args) {
        Main.main(args);
    }
}
