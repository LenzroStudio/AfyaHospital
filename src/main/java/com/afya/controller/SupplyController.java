package com.afya.controller;

import com.afya.dao.SupplyDAO;
import com.afya.models.Supply;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class SupplyController {

    public Pane getSupplyManagementView(Stage primaryStage, StackPane mainView) {
        VBox root = new VBox(12); // Reduce spacing for visibility!
        root.setStyle("-fx-padding: 10; -fx-background-color: #f7faff;");

        Label title = new Label("Supply Management");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9; -fx-padding: 0 0 12 0;");

        // Search bar
        HBox searchRow = new HBox(14);
        searchRow.setPadding(new Insets(0, 0, 16, 0));
        TextField nameSearch = new TextField();
        nameSearch.setPromptText("Search by Name");
        TextField categorySearch = new TextField();
        categorySearch.setPromptText("Search by Category");
        Button searchBtn = new Button("Search");
        Button clearBtn = new Button("Clear");
        searchBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        clearBtn.setStyle("-fx-background-color: #bbb; -fx-text-fill: white; -fx-font-weight: bold;");
        searchRow.getChildren().addAll(nameSearch, categorySearch, searchBtn, clearBtn);

        // Table
        TableView<Supply> table = new TableView<>();
        table.setPrefHeight(340);

        TableColumn<Supply, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getSupplyId())));
        TableColumn<Supply, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        TableColumn<Supply, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
        TableColumn<Supply, String> colQuantity = new TableColumn<>("Quantity");
        colQuantity.setCellValueFactory(
                data -> new SimpleStringProperty(String.valueOf(data.getValue().getQuantityAvailable())));
        TableColumn<Supply, String> colExpiry = new TableColumn<>("Expiry Date");
        colExpiry.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getExpiryDate()));

        table.getColumns().addAll(colId, colName, colCategory, colQuantity, colExpiry);

        ObservableList<Supply> supplyList = FXCollections.observableArrayList(SupplyDAO.getAllSupplies());
        table.setItems(supplyList);

        // Search logic
        searchBtn.setOnAction(e -> {
            String nameVal = nameSearch.getText().trim().toLowerCase();
            String categoryVal = categorySearch.getText().trim().toLowerCase();
            supplyList.setAll(SupplyDAO.getAllSupplies().stream().filter(s -> {
                boolean matchesName = nameVal.isEmpty() || s.getName().toLowerCase().contains(nameVal);
                boolean matchesCategory = categoryVal.isEmpty() || s.getCategory().toLowerCase().contains(categoryVal);
                return matchesName && matchesCategory;
            }).collect(Collectors.toCollection(FXCollections::observableArrayList)));
        });

        clearBtn.setOnAction(e -> {
            nameSearch.clear();
            categorySearch.clear();
            supplyList.setAll(SupplyDAO.getAllSupplies());
        });

        // Inputs: all in one line
        HBox inputRow = new HBox(10);
        inputRow.setPadding(new Insets(18, 0, 0, 0));
        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField categoryField = new TextField();
        categoryField.setPromptText("Category");
        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity");
        DatePicker expiryDatePicker = new DatePicker();
        expiryDatePicker.setPromptText("Expiry Date");
        inputRow.getChildren().addAll(nameField, categoryField, quantityField, expiryDatePicker);

        // Buttons below inputs
        HBox buttonRow = new HBox(18);
        buttonRow.setPadding(new Insets(8, 0, 0, 0));
        Button addBtn = new Button("Add");
        Button editBtn = new Button("Edit");
        Button deleteBtn = new Button("Delete");
        addBtn.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; -fx-font-weight: bold;");
        editBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteBtn.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-weight: bold;");
        buttonRow.getChildren().addAll(addBtn, editBtn, deleteBtn);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #d32f2f;");

        // CRUD logic
        addBtn.setOnAction(e -> {
            int quantity = 0;
            try {
                quantity = Integer.parseInt(quantityField.getText());
            } catch (Exception ex) {
            }
            String expiryDate = expiryDatePicker.getValue() != null ? expiryDatePicker.getValue().toString() : "";
            Supply newSupply = new Supply(0,
                    nameField.getText(),
                    categoryField.getText(),
                    quantity,
                    expiryDate);
            if (SupplyDAO.addSupply(newSupply)) {
                supplyList.setAll(SupplyDAO.getAllSupplies());
                messageLabel.setText("Supply added!");
            } else {
                messageLabel.setText("Error adding supply.");
            }
        });

        editBtn.setOnAction(e -> {
            Supply selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                int quantity = 0;
                try {
                    quantity = Integer.parseInt(quantityField.getText());
                } catch (Exception ex) {
                }
                String expiryDate = expiryDatePicker.getValue() != null ? expiryDatePicker.getValue().toString() : "";
                selected.setName(nameField.getText());
                selected.setCategory(categoryField.getText());
                selected.setQuantityAvailable(quantity);
                selected.setExpiryDate(expiryDate);
                if (SupplyDAO.updateSupply(selected)) {
                    supplyList.setAll(SupplyDAO.getAllSupplies());
                    messageLabel.setText("Supply updated!");
                } else {
                    messageLabel.setText("Error updating supply.");
                }
            }
        });

        deleteBtn.setOnAction(e -> {
            Supply selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (SupplyDAO.deleteSupply(selected.getSupplyId())) {
                    supplyList.setAll(SupplyDAO.getAllSupplies());
                    messageLabel.setText("Supply deleted!");
                } else {
                    messageLabel.setText("Error deleting supply.");
                }
            }
        });

        // Table row selection populates inputs
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                nameField.setText(newSel.getName());
                categoryField.setText(newSel.getCategory());
                quantityField.setText(String.valueOf(newSel.getQuantityAvailable()));
                if (newSel.getExpiryDate() != null && !newSel.getExpiryDate().isEmpty()) {
                    try {
                        expiryDatePicker.setValue(LocalDate.parse(newSel.getExpiryDate()));
                    } catch (Exception ignored) {
                        expiryDatePicker.setValue(null);
                    }
                } else {
                    expiryDatePicker.setValue(null);
                }
            } else {
                nameField.clear();
                categoryField.clear();
                quantityField.clear();
                expiryDatePicker.setValue(null);
            }
        });

        root.getChildren().addAll(title, searchRow, table, inputRow, buttonRow, messageLabel);

        return root;
    }
}