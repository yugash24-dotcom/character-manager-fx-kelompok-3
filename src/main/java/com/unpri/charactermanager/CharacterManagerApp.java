package com.unpri.charactermanager;

import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.view.CharacterController;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CharacterManagerApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/unpri/charactermanager/view/CharacterView.fxml")
        );
        Parent root = loader.load();

        CharacterController controller = loader.getController();
        CharacterManager manager = new CharacterManager();
        controller.setManager(manager);

        Scene scene = new Scene(root, 750, 500);
        stage.setTitle("Character Manager v0.7");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
