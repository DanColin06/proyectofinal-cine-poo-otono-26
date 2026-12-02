package com.cinemex.controllers;

import com.cinemex.util.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;

public class AboutController {
    @FXML private ImageView ivTmdbLogo;
    @FXML private Label lblLogoMissing;

    @FXML
    private void initialize() {
        InputStream logo = getClass().getResourceAsStream("/images/tmdb-logo.png");
        if (logo != null) {
            ivTmdbLogo.setImage(new Image(logo));
            lblLogoMissing.setVisible(false);
            lblLogoMissing.setManaged(false);
        }
    }

    @FXML
    private void handleBack() {
        Navigator.goTo("billboard.fxml", "Cinemex - Cartelera");
    }
}
