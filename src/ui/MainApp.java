package ui;

import db.DBConnection;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("Academic Course & Certification Portal  |  IS211/SIS211");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);

        navigateTo("main.fxml");

        stage.setOnCloseRequest(e -> {
            DBConnection.closeConnection();
            Platform.exit();
        });

        stage.show();
    }

    /**
     * Loads any FXML file from the resources/fxml/ folder and sets it as the current scene.
     * Called by every controller to switch screens.
     */
    public static void navigateTo(String fxmlFile) {
        try {
            URL resource = MainApp.class.getClassLoader()
                    .getResource("fxml/" + fxmlFile);
            if (resource == null)
                throw new IOException("FXML not found: fxml/" + fxmlFile);

            Parent root = FXMLLoader.load(resource);
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root, 1200, 750);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setScene(scene);
        } catch (IOException e) {
            System.err.println("[Nav] Failed to load " + fxmlFile + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
