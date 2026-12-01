package com.cinemex.model;

/**
 * Género de película. Se agregó en la Entrega 2 porque el requisito pide
 * guardar el catálogo de géneros en la base de datos y filtrar por género.
 */
public class Genre {

    private int idGenre;   // mismo id que TMDB
    private String name;

    public Genre(int idGenre, String name) {
        this.idGenre = idGenre;
        this.name = name;
    }

    public int getIdGenre() { return idGenre; }
    public void setIdGenre(int idGenre) { this.idGenre = idGenre; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }
}
