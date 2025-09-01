package com.afya;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        new com.afya.controller.LoginController().showLogin(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}