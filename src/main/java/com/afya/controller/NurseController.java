package com.afya.controller;

import com.afya.dao.NurseDAO;
import com.afya.models.Nurse;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

import java.util.stream.Collectors;

public class NurseController {

    public Pane getNurseManagementView(Stage primaryStage, StackPane mainView) {
        VBox root = new VBox(12); // Reduce spacing for visibility!
        root.setStyle("-fx-padding: 10; -fx-background-color: #f7faff;");

        Label title = new Label("Nurse Management");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9; -fx-padding: 0 0 12 0;");

        // Search bar
        HBox searchRow = new HBox(14);
        searchRow.setPadding(new Insets(0, 0, 16, 0));

        TextField firstNameSearch = new TextField();
        firstNameSearch.setPromptText("Search by First Name");
        TextField lastNameSearch = new TextField();
        lastNameSearch.setPromptText("Search by Last Name");
        TextField departmentSearch = new TextField();
        departmentSearch.setPromptText("Search by Department");

        Button searchBtn = new Button("Search");
        Button clearBtn = new Button("Clear");
        searchBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        clearBtn.setStyle("-fx-background-color: #bbb; -fx-text-fill: white; -fx-font-weight: bold;");
        searchRow.getChildren().addAll(firstNameSearch, lastNameSearch, departmentSearch, searchBtn, clearBtn);

        // Table
        TableView<Nurse> table = new TableView<>();
        table.setPrefHeight(340);

        TableColumn<Nurse, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getNurseId())));
        TableColumn<Nurse, String> colFirstName = new TableColumn<>("First Name");
        colFirstName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFirstName()));
        TableColumn<Nurse, String> colLastName = new TableColumn<>("Last Name");
        colLastName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLastName()));
        TableColumn<Nurse, String> colDepartment = new TableColumn<>("Department");
        colDepartment.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDepartment()));
        TableColumn<Nurse, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));
        TableColumn<Nurse, String> colShift = new TableColumn<>("Shift");
        colShift.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getShift()));

        table.getColumns().addAll(colId, colFirstName, colLastName, colDepartment, colPhone, colShift);

        ObservableList<Nurse> nurseList = FXCollections.observableArrayList(NurseDAO.getAllNurses());
        table.setItems(nurseList);

        // Inputs: all in one line
        HBox inputRow = new HBox(10);
        inputRow.setPadding(new Insets(18, 0, 0, 0));
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First Name");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");
        TextField departmentField = new TextField();
        departmentField.setPromptText("Department");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        TextField shiftField = new TextField();
        shiftField.setPromptText("Shift");
        inputRow.getChildren().addAll(firstNameField, lastNameField, departmentField, phoneField, shiftField);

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

        // Search logic
        searchBtn.setOnAction(e -> {
            String firstNameVal = firstNameSearch.getText().trim().toLowerCase();
            String lastNameVal = lastNameSearch.getText().trim().toLowerCase();
            String deptVal = departmentSearch.getText().trim().toLowerCase();
            nurseList.setAll(NurseDAO.getAllNurses().stream().filter(n -> {
                boolean matchesFirstName = firstNameVal.isEmpty()
                        || n.getFirstName().toLowerCase().contains(firstNameVal);
                boolean matchesLastName = lastNameVal.isEmpty() || n.getLastName().toLowerCase().contains(lastNameVal);
                boolean matchesDept = deptVal.isEmpty() || n.getDepartment().toLowerCase().contains(deptVal);
                return matchesFirstName && matchesLastName && matchesDept;
            }).collect(Collectors.toCollection(FXCollections::observableArrayList)));
        });

        clearBtn.setOnAction(e -> {
            firstNameSearch.clear();
            lastNameSearch.clear();
            departmentSearch.clear();
            nurseList.setAll(NurseDAO.getAllNurses());
        });

        // CRUD logic
        addBtn.setOnAction(e -> {
            Nurse newNurse = new Nurse(0,
                    firstNameField.getText(),
                    lastNameField.getText(),
                    departmentField.getText(),
                    phoneField.getText(),
                    shiftField.getText());
            if (NurseDAO.addNurse(newNurse)) {
                nurseList.setAll(NurseDAO.getAllNurses());
                messageLabel.setText("Nurse added!");
            } else {
                messageLabel.setText("Error adding nurse.");
            }
        });

        editBtn.setOnAction(e -> {
            Nurse selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selected.setFirstName(firstNameField.getText());
                selected.setLastName(lastNameField.getText());
                selected.setDepartment(departmentField.getText());
                selected.setPhone(phoneField.getText());
                selected.setShift(shiftField.getText());
                if (NurseDAO.updateNurse(selected)) {
                    nurseList.setAll(NurseDAO.getAllNurses());
                    messageLabel.setText("Nurse updated!");
                } else {
                    messageLabel.setText("Error updating nurse.");
                }
            }
        });

        deleteBtn.setOnAction(e -> {
            Nurse selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (NurseDAO.deleteNurse(selected.getNurseId())) {
                    nurseList.setAll(NurseDAO.getAllNurses());
                    messageLabel.setText("Nurse deleted!");
                } else {
                    messageLabel.setText("Error deleting nurse.");
                }
            }
        });

        // Table row selection populates inputs
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                firstNameField.setText(newSel.getFirstName());
                lastNameField.setText(newSel.getLastName());
                departmentField.setText(newSel.getDepartment());
                phoneField.setText(newSel.getPhone());
                shiftField.setText(newSel.getShift());
            } else {
                firstNameField.clear();
                lastNameField.clear();
                departmentField.clear();
                phoneField.clear();
                shiftField.clear();
            }
        });

        root.getChildren().addAll(title, searchRow, table, inputRow, buttonRow, messageLabel);

        return root;
    }
}