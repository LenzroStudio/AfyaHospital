package com.afya.controller;

import com.afya.dao.PatientDAO;
import com.afya.models.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDate;
import java.util.stream.Collectors;

public class PatientController {

    public Pane getPatientManagementView(Stage primaryStage, StackPane mainView) {
        VBox root = new VBox(10);
        root.setStyle("-fx-background-color: #f7faff; -fx-padding: 10 0 0 0;");

        Label title = new Label("Patient Management");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9; -fx-padding: 0 0 12 0;");

        // Search bar
        HBox searchRow = new HBox(14);
        searchRow.setPadding(new Insets(0, 0, 16, 36));

        TextField firstNameSearch = new TextField();
        firstNameSearch.setPromptText("Search by First Name");
        TextField lastNameSearch = new TextField();
        lastNameSearch.setPromptText("Search by Last Name");
        TextField phoneSearch = new TextField();
        phoneSearch.setPromptText("Search by Phone");

        Button searchBtn = new Button("Search");
        Button clearBtn = new Button("Clear");
        searchBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        clearBtn.setStyle("-fx-background-color: #bbb; -fx-text-fill: white; -fx-font-weight: bold;");
        searchRow.getChildren().addAll(firstNameSearch, lastNameSearch, phoneSearch, searchBtn, clearBtn);

        // Table
        TableView<Patient> table = new TableView<>();
        table.setPrefHeight(340);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Patient, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getPatientId())));
        TableColumn<Patient, String> colFirstName = new TableColumn<>("First Name");
        colFirstName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstName()));
        TableColumn<Patient, String> colLastName = new TableColumn<>("Last Name");
        colLastName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLastName()));
        TableColumn<Patient, String> colDOB = new TableColumn<>("DOB");
        colDOB.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDob()));
        TableColumn<Patient, String> colGender = new TableColumn<>("Gender");
        colGender.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender()));
        TableColumn<Patient, String> colAddress = new TableColumn<>("Address");
        colAddress.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAddress()));
        TableColumn<Patient, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));

        table.getColumns().addAll(colId, colFirstName, colLastName, colDOB, colGender, colAddress, colPhone);

        ObservableList<Patient> patientList = FXCollections.observableArrayList(PatientDAO.getAllPatients());
        table.setItems(patientList);

        // Inputs: all in one line
        HBox inputRow = new HBox(10);
        inputRow.setPadding(new Insets(18, 36, 0, 36));
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");
        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("DOB");
        TextField genderField = new TextField();
        genderField.setPromptText("Gender");
        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        inputRow.getChildren().addAll(firstNameField, lastNameField, dobPicker, genderField, addressField, phoneField);

        // Buttons below inputs
        HBox buttonRow = new HBox(18);
        buttonRow.setPadding(new Insets(10, 36, 0, 36));
        Button addBtn = new Button("Add");
        Button editBtn = new Button("Edit");
        Button deleteBtn = new Button("Delete");
        addBtn.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; -fx-font-weight: bold;");
        editBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteBtn.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-weight: bold;");
        buttonRow.getChildren().addAll(addBtn, editBtn, deleteBtn);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #e53935; -fx-font-size: 15; -fx-padding: 8 0 0 0;");

        // Search logic
        searchBtn.setOnAction(e -> {
            String firstNameVal = firstNameSearch.getText().trim().toLowerCase();
            String lastNameVal = lastNameSearch.getText().trim().toLowerCase();
            String phoneVal = phoneSearch.getText().trim().toLowerCase();
            patientList.setAll(PatientDAO.getAllPatients().stream().filter(p -> {
                boolean matchesFirstName = firstNameVal.isEmpty() || p.getFirstName().toLowerCase().contains(firstNameVal);
                boolean matchesLastName = lastNameVal.isEmpty() || p.getLastName().toLowerCase().contains(lastNameVal);
                boolean matchesPhone = phoneVal.isEmpty() || (p.getPhone() != null && p.getPhone().toLowerCase().contains(phoneVal));
                return matchesFirstName && matchesLastName && matchesPhone;
            }).collect(Collectors.toCollection(FXCollections::observableArrayList)));
        });

        clearBtn.setOnAction(e -> {
            firstNameSearch.clear();
            lastNameSearch.clear();
            phoneSearch.clear();
            patientList.setAll(PatientDAO.getAllPatients());
        });

        // CRUD logic
        addBtn.setOnAction(e -> {
            LocalDate dob = dobPicker.getValue();
            Patient newPatient = new Patient(0,
                    firstNameField.getText(),
                    lastNameField.getText(),
                    dob != null ? dob.toString() : "",
                    genderField.getText(),
                    addressField.getText(),
                    phoneField.getText());
            if (PatientDAO.addPatient(newPatient)) {
                patientList.setAll(PatientDAO.getAllPatients());
                messageLabel.setText("Patient added!");
            } else {
                messageLabel.setText("Error adding patient.");
            }
        });

        editBtn.setOnAction(e -> {
            Patient selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                LocalDate dob = dobPicker.getValue();
                selected.setFirstName(firstNameField.getText());
                selected.setLastName(lastNameField.getText());
                selected.setDob(dob != null ? dob.toString() : "");
                selected.setGender(genderField.getText());
                selected.setAddress(addressField.getText());
                selected.setPhone(phoneField.getText());
                if (PatientDAO.updatePatient(selected)) {
                    patientList.setAll(PatientDAO.getAllPatients());
                    messageLabel.setText("Patient updated!");
                } else {
                    messageLabel.setText("Error updating patient.");
                }
            }
        });

        deleteBtn.setOnAction(e -> {
            Patient selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (PatientDAO.deletePatient(selected.getPatientId())) {
                    patientList.setAll(PatientDAO.getAllPatients());
                    messageLabel.setText("Patient deleted!");
                } else {
                    messageLabel.setText("Error deleting patient.");
                }
            }
        });

        // Set form fields when table row selected
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                firstNameField.setText(newSel.getFirstName());
                lastNameField.setText(newSel.getLastName());
                if (newSel.getDob() != null && !newSel.getDob().isEmpty()) {
                    try {
                        dobPicker.setValue(LocalDate.parse(newSel.getDob()));
                    } catch (Exception ignored) {
                        dobPicker.setValue(null);
                    }
                } else {
                    dobPicker.setValue(null);
                }
                genderField.setText(newSel.getGender());
                addressField.setText(newSel.getAddress());
                phoneField.setText(newSel.getPhone());
            } else {
                firstNameField.clear();
                lastNameField.clear();
                dobPicker.setValue(null);
                genderField.clear();
                addressField.clear();
                phoneField.clear();
            }
        });

        root.getChildren().addAll(title, searchRow, table, inputRow, buttonRow, messageLabel);

        return root;
    }
}