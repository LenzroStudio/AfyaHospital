package com.afya.controller;

import com.afya.dao.SupplyUsageDAO;
import com.afya.dao.SupplyDAO;
import com.afya.dao.DoctorDAO;
import com.afya.dao.NurseDAO;
import com.afya.models.Supply;
import com.afya.models.Doctor;
import com.afya.models.Nurse;
import com.afya.models.SupplyUsage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDate;

public class SupplyUsageController {

    public Pane getSupplyUsageView(Stage primaryStage, StackPane mainView) {
        VBox root = new VBox(12); // Consistent spacing
        root.setStyle("-fx-padding: 10; -fx-background-color: #f7faff;");

        Label title = new Label("Supply Usage Log");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9; -fx-padding: 0 0 12 0;");

        // Table
        TableView<SupplyUsage> table = new TableView<>();
        table.setPrefHeight(340);

        TableColumn<SupplyUsage, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getUsageId())));
        TableColumn<SupplyUsage, String> colSupply = new TableColumn<>("Supply Name");
        colSupply.setCellValueFactory(data -> {
            Supply sup = SupplyDAO.getSupplyById(data.getValue().getSupplyId());
            return new SimpleStringProperty(sup != null ? sup.getName() : "Unknown");
        });
        TableColumn<SupplyUsage, String> colUserType = new TableColumn<>("Staff Type");
        colUserType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUserType()));
        TableColumn<SupplyUsage, String> colUser = new TableColumn<>("Staff Name");
        colUser.setCellValueFactory(data -> {
            String type = data.getValue().getUserType();
            int uid = data.getValue().getUserId();
            String name = "Unknown";
            if ("Doctor".equals(type)) {
                Doctor doc = DoctorDAO.getDoctorById(uid);
                if (doc != null)
                    name = doc.getFirstName() + " " + doc.getLastName();
            } else if ("Nurse".equals(type)) {
                Nurse nurse = NurseDAO.getNurseById(uid);
                if (nurse != null)
                    name = nurse.getFirstName() + " " + nurse.getLastName();
            }
            return new SimpleStringProperty(name);
        });
        TableColumn<SupplyUsage, String> colQuantity = new TableColumn<>("Quantity");
        colQuantity.setCellValueFactory(
                data -> new SimpleStringProperty(String.valueOf(data.getValue().getQuantityUsed())));
        TableColumn<SupplyUsage, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsageDate()));

        table.getColumns().addAll(colId, colSupply, colUserType, colUser, colQuantity, colDate);

        ObservableList<SupplyUsage> usageList = FXCollections.observableArrayList(SupplyUsageDAO.getAllUsages());
        table.setItems(usageList);

        // Inputs: all in one line
        HBox inputRow = new HBox(10);
        inputRow.setPadding(new Insets(18, 0, 0, 0));
        TextField supplyIdField = new TextField();
        supplyIdField.setPromptText("Supply ID");

        ComboBox<String> userTypeBox = new ComboBox<>(FXCollections.observableArrayList("Doctor", "Nurse"));
        userTypeBox.setPromptText("User Type");

        TextField userIdField = new TextField();
        userIdField.setPromptText("User ID");

        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity Used");

        DatePicker usageDatePicker = new DatePicker();
        usageDatePicker.setPromptText("Usage Date");

        inputRow.getChildren().addAll(supplyIdField, userTypeBox, userIdField, quantityField, usageDatePicker);

        // Buttons below inputs
        HBox buttonRow = new HBox(18);
        buttonRow.setPadding(new Insets(8, 0, 0, 0));
        Button recordBtn = new Button("Record Usage");
        recordBtn.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; -fx-font-weight: bold;");
        buttonRow.getChildren().addAll(recordBtn);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #d32f2f;");

        // CRUD logic
        recordBtn.setOnAction(e -> {
            int supplyId = 0;
            try {
                supplyId = Integer.parseInt(supplyIdField.getText());
            } catch (Exception ex) {
            }
            String userType = userTypeBox.getValue();
            int userId = 0;
            try {
                userId = Integer.parseInt(userIdField.getText());
            } catch (Exception ex) {
            }
            int quantity = 0;
            try {
                quantity = Integer.parseInt(quantityField.getText());
            } catch (Exception ex) {
            }
            String usageDate = usageDatePicker.getValue() != null ? usageDatePicker.getValue().toString() : "";

            boolean validSupply = SupplyDAO.getSupplyById(supplyId) != null;
            boolean validUser = false;
            if ("Doctor".equals(userType)) {
                validUser = DoctorDAO.getDoctorById(userId) != null;
            } else if ("Nurse".equals(userType)) {
                validUser = NurseDAO.getNurseById(userId) != null;
            }
            boolean valid = validSupply && validUser && quantity > 0 && !usageDate.isEmpty();

            if (valid) {
                SupplyUsage usage = new SupplyUsage(0, supplyId, userType, userId, quantity, usageDate);
                if (SupplyUsageDAO.addUsage(usage)) {
                    usageList.setAll(SupplyUsageDAO.getAllUsages());
                    messageLabel.setText("Supply usage recorded!");
                } else {
                    messageLabel.setText("Error recording usage.");
                }
            } else {
                messageLabel.setText("Fill all fields correctly. Check IDs exist.");
            }
        });

        // Table selection does not populate inputs (since it's a log, not an editable
        // record)

        root.getChildren().addAll(title, table, inputRow, buttonRow, messageLabel);

        return root;
    }
}