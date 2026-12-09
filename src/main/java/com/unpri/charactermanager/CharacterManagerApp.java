package com.unpri.charactermanager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Titik masuk Character Manager v0.7 (versi uji: hanya jendela kosong). */
public class CharacterManagerApp extends Application {

    @Override
    public void start(Stage stage) {                              // dipanggil JavaFX di FX thread
        Label hello = new Label("JavaFX menyala!");               // satu node di scene graph
        Scene scene = new Scene(new StackPane(hello), 480, 320);  // adegan 480x320 berisi hello
        stage.setTitle("Character Manager v0.7");                 // judul di title bar
        stage.setScene(scene);                                    // pasang adegan ke panggung
        stage.show();                                             // tampilkan jendela
    }

    public static void main(String[] args) {
        launch(args);                                             // menyalakan runtime JavaFX
    }
}