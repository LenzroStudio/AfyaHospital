package com.afya.controller;

import com.afya.util.DBUtil;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.DropShadow;

public class LoginController {
    public void showLogin(Stage primaryStage) {
        VBox root = new VBox(20);
        root.setStyle("-fx-padding: 40; -fx-alignment: center; -fx-background-color: #23272f;");

        ImageView logoImage = new ImageView();
        try {
            Image logo = new Image(getClass().getResourceAsStream("/images/logo.png"));
            logoImage.setImage(logo);
            logoImage.setFitWidth(120);
            logoImage.setPreserveRatio(true);

            // Wait for layout before applying clip
            logoImage.layoutBoundsProperty().addListener((obs, oldVal, newVal) -> {
                Rectangle clip = new Rectangle(newVal.getWidth(), newVal.getHeight());
                clip.setArcWidth(36); // medium radius
                clip.setArcHeight(36);
                logoImage.setClip(clip);
            });

            // Drop shadow
            DropShadow ds = new DropShadow();
            ds.setRadius(8);
            ds.setOffsetY(2);
            ds.setColor(javafx.scene.paint.Color.web("#222"));
            logoImage.setEffect(ds);
        } catch (Exception e) {
            // Logo not found, ignore
        }

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setStyle(
                "-fx-background-color: #2c313c; -fx-text-fill: #fff; -fx-prompt-text-fill: #888; -fx-border-radius: 6; -fx-background-radius: 6;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle(
                "-fx-background-color: #2c313c; -fx-text-fill: #fff; -fx-prompt-text-fill: #888; -fx-border-radius: 6; -fx-background-radius: 6;");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #ff5252; -fx-font-size: 13;");
        errorLabel.setVisible(false);

        Button loginButton = new Button("Login");
        loginButton.setStyle(
                "-fx-background-color: #1976d2; -fx-text-fill: white; -fx-font-size: 15; -fx-background-radius: 6; -fx-padding: 8 24; -fx-cursor: hand;");
        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.getText();
            if (DBUtil.authenticateAdmin(email, password)) {
                errorLabel.setVisible(false);
                DashboardController dashboard = new DashboardController();
                dashboard.showDashboard(primaryStage);
            } else {
                errorLabel.setText("Invalid email or password. Try again.");
                errorLabel.setVisible(true);
            }
        });

        // Responsive layout
        root.widthProperty().addListener((obs, oldVal, newVal) -> {
            double w = newVal.doubleValue();
            logoImage.setFitWidth(Math.max(80, Math.min(160, w * 0.3)));
            emailField.setMaxWidth(Math.max(220, Math.min(340, w * 0.7)));
            passwordField.setMaxWidth(emailField.getMaxWidth());
            loginButton.setMaxWidth(emailField.getMaxWidth());
        });

        root.getChildren().addAll(logoImage, emailField, passwordField, loginButton, errorLabel);

        Scene scene = new Scene(root, 420, 400);
        scene.getStylesheets().add("https://fonts.googleapis.com/css2?family=Roboto:wght@400;700&display=swap");
        primaryStage.setTitle("Afya Hospital Management System");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(400);
        primaryStage.setMaximized(false); // Start windowed, not fullscreen
        primaryStage.show();
    }
}