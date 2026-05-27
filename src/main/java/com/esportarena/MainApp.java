package com.esportarena;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Az alkalmazás belépési pontja.
 * JavaFX Application osztályból örökli az indítási logikát.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        URL fxmlUrl = getClass().getResource("/com/esportarena/main-view.fxml");
        if (fxmlUrl == null) {
            throw new IOException("Nem található az FXML fájl: /com/esportarena/main-view.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(loader.load(), 1200, 750);

        URL cssUrl = getClass().getResource("/com/esportarena/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Esport-Arena – Bajnokság Eredménykövető");
        primaryStage.setScene(scene);
        primaryStage.show();

        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
    }

    public static void main(String[] args) {
        launch(args);
    }
}