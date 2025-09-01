package com.afya.controller;

import com.afya.dao.DoctorDAO;
import com.afya.models.Doctor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

import java.util.stream.Collectors;

public class DoctorController {

    public Pane getDoctorManagementView(Stage primaryStage, StackPane mainView) {
        VBox root = new VBox(10);
        root.setStyle("-fx-padding: 10; -fx-background-color: #f7faff;");

        Label title = new Label("Doctor Management");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9; -fx-padding: 0 0 12 0;");

        // Search bar
        HBox searchRow = new HBox(14);
        searchRow.setPadding(new Insets(0, 0, 16, 0));

        TextField firstNameSearch = new TextField();
        firstNameSearch.setPromptText("Search by First Name");
        TextField lastNameSearch = new TextField();
        lastNameSearch.setPromptText("Search by Last Name");
        TextField specialtySearch = new TextField();
        specialtySearch.setPromptText("Search by Specialty");

        Button searchBtn = new Button("Search");
        Button clearBtn = new Button("Clear");
        searchBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        clearBtn.setStyle("-fx-background-color: #bbb; -fx-text-fill: white; -fx-font-weight: bold;");
        searchRow.getChildren().addAll(firstNameSearch, lastNameSearch, specialtySearch, searchBtn, clearBtn);

        // Table
        TableView<Doctor> table = new TableView<>();
        table.setPrefHeight(340);

        TableColumn<Doctor, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getDoctorId())));
        TableColumn<Doctor, String> colFirstName = new TableColumn<>("First Name");
        colFirstName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstName()));
        TableColumn<Doctor, String> colLastName = new TableColumn<>("Last Name");
        colLastName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLastName()));
        TableColumn<Doctor, String> colSpecialty = new TableColumn<>("Specialty");
        colSpecialty.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSpecialty()));
        TableColumn<Doctor, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));
        TableColumn<Doctor, String> colAddress = new TableColumn<>("Address");
        colAddress.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAddress()));

        table.getColumns().addAll(colId, colFirstName, colLastName, colSpecialty, colPhone, colAddress);

        ObservableList<Doctor> doctorList = FXCollections.observableArrayList(DoctorDAO.getAllDoctors());
        table.setItems(doctorList);

        // Inputs: all in one line
        HBox inputRow = new HBox(10);
        inputRow.setPadding(new Insets(18, 0, 0, 0));
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");
        TextField specialtyField = new TextField();
        specialtyField.setPromptText("Specialty");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        inputRow.getChildren().addAll(firstNameField, lastNameField, specialtyField, phoneField, addressField);

        // Buttons below inputs
        HBox buttonRow = new HBox(18);
        buttonRow.setPadding(new Insets(10, 0, 0, 0));
        Button addBtn = new Button("Add");
        Button editBtn = new Button("Edit");
        Button deleteBtn = new Button("Delete");
        addBtn.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; -fx-font-weight: bold;");
        editBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteBtn.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-weight: bold;");
        buttonRow.getChildren().addAll(addBtn, editBtn, deleteBtn);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #d32f2f;");

        // Search logic
        searchBtn.setOnAction(e -> {
            String firstNameVal = firstNameSearch.getText().trim().toLowerCase();
            String lastNameVal = lastNameSearch.getText().trim().toLowerCase();
            String specialtyVal = specialtySearch.getText().trim().toLowerCase();
            doctorList.setAll(DoctorDAO.getAllDoctors().stream().filter(d -> {
                boolean matchesFirstName = firstNameVal.isEmpty()
                        || d.getFirstName().toLowerCase().contains(firstNameVal);
                boolean matchesLastName = lastNameVal.isEmpty() || d.getLastName().toLowerCase().contains(lastNameVal);
                boolean matchesSpecialty = specialtyVal.isEmpty()
                        || d.getSpecialty().toLowerCase().contains(specialtyVal);
                return matchesFirstName && matchesLastName && matchesSpecialty;
            }).collect(Collectors.toCollection(FXCollections::observableArrayList)));
        });

        clearBtn.setOnAction(e -> {
            firstNameSearch.clear();
            lastNameSearch.clear();
            specialtySearch.clear();
            doctorList.setAll(DoctorDAO.getAllDoctors());
        });

        // CRUD logic
        addBtn.setOnAction(e -> {
            Doctor newDoctor = new Doctor(0,
                    firstNameField.getText(),
                    lastNameField.getText(),
                    specialtyField.getText(),
                    phoneField.getText(),
                    addressField.getText());
            if (DoctorDAO.addDoctor(newDoctor)) {
                doctorList.setAll(DoctorDAO.getAllDoctors());
                messageLabel.setText("Doctor added!");
            } else {
                messageLabel.setText("Error adding doctor.");
            }
        });

        editBtn.setOnAction(e -> {
            Doctor selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selected.setFirstName(firstNameField.getText());
                selected.setLastName(lastNameField.getText());
                selected.setSpecialty(specialtyField.getText());
                selected.setPhone(phoneField.getText());
                selected.setAddress(addressField.getText());
                if (DoctorDAO.updateDoctor(selected)) {
                    doctorList.setAll(DoctorDAO.getAllDoctors());
                    messageLabel.setText("Doctor updated!");
                } else {
                    messageLabel.setText("Error updating doctor.");
                }
            }
        });

        deleteBtn.setOnAction(e -> {
            Doctor selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (DoctorDAO.deleteDoctor(selected.getDoctorId())) {
                    doctorList.setAll(DoctorDAO.getAllDoctors());
                    messageLabel.setText("Doctor deleted!");
                } else {
                    messageLabel.setText("Error deleting doctor.");
                }
            }
        });

        // Populate form on table select
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                firstNameField.setText(newSel.getFirstName());
                lastNameField.setText(newSel.getLastName());
                specialtyField.setText(newSel.getSpecialty());
                phoneField.setText(newSel.getPhone());
                addressField.setText(newSel.getAddress());
            } else {
                firstNameField.clear();
                lastNameField.clear();
                specialtyField.clear();
                phoneField.clear();
                addressField.clear();
            }
        });

        root.getChildren().addAll(title, searchRow, table, inputRow, buttonRow, messageLabel);

        return root;
    }
}