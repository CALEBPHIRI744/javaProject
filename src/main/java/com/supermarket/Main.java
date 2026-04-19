package com.supermarket;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// main entry page
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the login screen
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/supermarket/views/login.fxml"));
        Scene scene = new Scene(loader.load(), 500, 450);

        primaryStage.setTitle("Supermarket POS - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
