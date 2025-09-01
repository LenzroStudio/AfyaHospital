package com.afya.controller;

import com.afya.dao.TreatmentDAO;
import com.afya.dao.PatientDAO;
import com.afya.dao.DoctorDAO;
import com.afya.dao.NurseDAO;
import com.afya.models.Treatment;
import com.afya.models.Patient;
import com.afya.models.Doctor;
import com.afya.models.Nurse;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;
import java.time.LocalDate;
import java.util.stream.Collectors;

public class TreatmentController {

    // Helper methods outside any other method
    private Patient findPatientByName(String name) {
        String val = name.trim().toLowerCase();
        return PatientDAO.getAllPatients().stream()
                .filter(p -> (p.getFirstName() + " " + p.getLastName()).trim().toLowerCase().equals(val))
                .findFirst().orElse(null);
    }

    private Doctor findDoctorByName(String name) {
        String val = name.trim().toLowerCase();
        return DoctorDAO.getAllDoctors().stream()
                .filter(d -> (d.getFirstName() + " " + d.getLastName()).trim().toLowerCase().equals(val))
                .findFirst().orElse(null);
    }

    private Nurse findNurseByName(String name) {
        String val = name.trim().toLowerCase();
        return NurseDAO.getAllNurses().stream()
                .filter(n -> (n.getFirstName() + " " + n.getLastName()).trim().toLowerCase().equals(val))
                .findFirst().orElse(null);
    }

    public Pane getTreatmentManagementView(Stage primaryStage, StackPane mainView) {
        VBox root = new VBox(18);
        root.setStyle("-fx-padding: 10; -fx-background-color: #f7faff;");

        // Search bar
        HBox searchRow = new HBox(14);
        searchRow.setPadding(new Insets(0, 0, 16, 0));

        TextField patientSearch = new TextField();
        patientSearch.setPromptText("Search by Patient Name");
        TextField doctorSearch = new TextField();
        doctorSearch.setPromptText("Search by Doctor Name");
        TextField nurseSearch = new TextField();
        nurseSearch.setPromptText("Search by Nurse Name");

        Button searchBtn = new Button("Search");
        Button clearBtn = new Button("Clear");
        searchBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        clearBtn.setStyle("-fx-background-color: #bbb; -fx-text-fill: white; -fx-font-weight: bold;");
        searchRow.getChildren().addAll(patientSearch, doctorSearch, nurseSearch, searchBtn, clearBtn);

        // Table
        TableView<Treatment> table = new TableView<>();
        table.setPrefHeight(340);

        TableColumn<Treatment, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getTreatmentId())));
        TableColumn<Treatment, String> colPatientId = new TableColumn<>("Patient");
        colPatientId.setCellValueFactory(data -> {
            Patient p = PatientDAO.getPatientById(data.getValue().getPatientId());
            String name = (p != null) ? p.getFirstName() + " " + p.getLastName()
                    : String.valueOf(data.getValue().getPatientId());
            return new SimpleStringProperty(name);
        });
        TableColumn<Treatment, String> colDoctorId = new TableColumn<>("Doctor");
        colDoctorId.setCellValueFactory(data -> {
            Doctor d = DoctorDAO.getDoctorById(data.getValue().getDoctorId());
            String name = (d != null) ? d.getFirstName() + " " + d.getLastName()
                    : String.valueOf(data.getValue().getDoctorId());
            return new SimpleStringProperty(name);
        });
        TableColumn<Treatment, String> colNurseId = new TableColumn<>("Nurse");
        colNurseId.setCellValueFactory(data -> {
            Nurse n = NurseDAO.getNurseById(data.getValue().getNurseId());
            String name = (n != null) ? n.getFirstName() + " " + n.getLastName()
                    : String.valueOf(data.getValue().getNurseId());
            return new SimpleStringProperty(name);
        });
        TableColumn<Treatment, String> colDiagnosis = new TableColumn<>("Diagnosis");
        colDiagnosis.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDiagnosis()));
        TableColumn<Treatment, String> colDetails = new TableColumn<>("Details");
        colDetails.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTreatmentDetails()));
        TableColumn<Treatment, String> colIssueDate = new TableColumn<>("Issue Date");
        colIssueDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIssueDate()));
        TableColumn<Treatment, String> colReturnDate = new TableColumn<>("Return Date");
        colReturnDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReturnDate()));

        table.getColumns().addAll(colId, colPatientId, colDoctorId, colNurseId, colDiagnosis, colDetails, colIssueDate,
                colReturnDate);

        ObservableList<Treatment> treatmentList = FXCollections.observableArrayList(TreatmentDAO.getAllTreatments());
        table.setItems(treatmentList);

        // Inputs: all in one line (TextFields for patient/doctor/nurse name!)
        HBox inputRow = new HBox(10);
        inputRow.setPadding(new Insets(18, 0, 0, 0));

        TextField patientNameField = new TextField();
        patientNameField.setPromptText("Patient Name");
        TextField doctorNameField = new TextField();
        doctorNameField.setPromptText("Doctor Name");
        TextField nurseNameField = new TextField();
        nurseNameField.setPromptText("Nurse Name");

        TextField diagnosisField = new TextField();
        diagnosisField.setPromptText("Diagnosis");
        TextField detailsField = new TextField();
        detailsField.setPromptText("Treatment Details");
        DatePicker issueDatePicker = new DatePicker();
        issueDatePicker.setPromptText("Issue Date");
        DatePicker returnDatePicker = new DatePicker();
        returnDatePicker.setPromptText("Return Date");

        inputRow.getChildren().addAll(patientNameField, doctorNameField, nurseNameField, diagnosisField, detailsField,
                issueDatePicker, returnDatePicker);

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
            String patientVal = patientSearch.getText().trim().toLowerCase();
            String doctorVal = doctorSearch.getText().trim().toLowerCase();
            String nurseVal = nurseSearch.getText().trim().toLowerCase();

            treatmentList.setAll(TreatmentDAO.getAllTreatments().stream().filter(t -> {
                boolean matchesPatient = patientVal.isEmpty() || (PatientDAO.getPatientById(t.getPatientId()) != null &&
                        (PatientDAO.getPatientById(t.getPatientId()).getFirstName() + " " +
                                PatientDAO.getPatientById(t.getPatientId()).getLastName()).toLowerCase()
                                .contains(patientVal));
                boolean matchesDoctor = doctorVal.isEmpty() || (DoctorDAO.getDoctorById(t.getDoctorId()) != null &&
                        (DoctorDAO.getDoctorById(t.getDoctorId()).getFirstName() + " " +
                                DoctorDAO.getDoctorById(t.getDoctorId()).getLastName()).toLowerCase()
                                .contains(doctorVal));
                boolean matchesNurse = nurseVal.isEmpty() || (NurseDAO.getNurseById(t.getNurseId()) != null &&
                        (NurseDAO.getNurseById(t.getNurseId()).getFirstName() + " " +
                                NurseDAO.getNurseById(t.getNurseId()).getLastName()).toLowerCase().contains(nurseVal));
                return matchesPatient && matchesDoctor && matchesNurse;
            }).collect(Collectors.toCollection(FXCollections::observableArrayList)));
        });

        clearBtn.setOnAction(e -> {
            patientSearch.clear();
            doctorSearch.clear();
            nurseSearch.clear();
            treatmentList.setAll(TreatmentDAO.getAllTreatments());
        });

        // Add Treatment
        addBtn.setOnAction(e -> {
            Patient p = findPatientByName(patientNameField.getText());
            Doctor d = findDoctorByName(doctorNameField.getText());
            Nurse n = findNurseByName(nurseNameField.getText());
            LocalDate issueDate = issueDatePicker.getValue();
            LocalDate returnDate = returnDatePicker.getValue();
            if (p == null || d == null || n == null || issueDate == null || returnDate == null ||
                    diagnosisField.getText().trim().isEmpty() || detailsField.getText().trim().isEmpty()) {
                messageLabel.setText("Fill all fields and use valid Patient/Doctor/Nurse names.");
                return;
            }
            Treatment newTreatment = new Treatment(0, p.getPatientId(), d.getDoctorId(), n.getNurseId(),
                    diagnosisField.getText(), detailsField.getText(), issueDate.toString(), returnDate.toString());
            if (TreatmentDAO.addTreatment(newTreatment)) {
                treatmentList.setAll(TreatmentDAO.getAllTreatments());
                messageLabel.setText("Treatment added!");
            } else {
                messageLabel.setText("Error adding treatment.");
            }
        });

        // Edit Treatment
        editBtn.setOnAction(e -> {
            Treatment selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Patient p = findPatientByName(patientNameField.getText());
                Doctor d = findDoctorByName(doctorNameField.getText());
                Nurse n = findNurseByName(nurseNameField.getText());
                LocalDate issueDate = issueDatePicker.getValue();
                LocalDate returnDate = returnDatePicker.getValue();
                if (p == null || d == null || n == null || issueDate == null || returnDate == null ||
                        diagnosisField.getText().trim().isEmpty() || detailsField.getText().trim().isEmpty()) {
                    messageLabel.setText("Fill all fields and use valid Patient/Doctor/Nurse names.");
                    return;
                }
                selected.setPatientId(p.getPatientId());
                selected.setDoctorId(d.getDoctorId());
                selected.setNurseId(n.getNurseId());
                selected.setDiagnosis(diagnosisField.getText());
                selected.setTreatmentDetails(detailsField.getText());
                selected.setIssueDate(issueDate.toString());
                selected.setReturnDate(returnDate.toString());
                if (TreatmentDAO.updateTreatment(selected)) {
                    treatmentList.setAll(TreatmentDAO.getAllTreatments());
                    messageLabel.setText("Treatment updated!");
                } else {
                    messageLabel.setText("Error updating treatment.");
                }
            }
        });

        // Delete Treatment
        deleteBtn.setOnAction(e -> {
            Treatment selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (TreatmentDAO.deleteTreatment(selected.getTreatmentId())) {
                    treatmentList.setAll(TreatmentDAO.getAllTreatments());
                    messageLabel.setText("Treatment deleted!");
                } else {
                    messageLabel.setText("Error deleting treatment.");
                }
            }
        });

        // Table row selection populates inputs
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                Patient p = PatientDAO.getPatientById(newSel.getPatientId());
                Doctor d = DoctorDAO.getDoctorById(newSel.getDoctorId());
                Nurse n = NurseDAO.getNurseById(newSel.getNurseId());
                patientNameField.setText((p != null) ? p.getFirstName() + " " + p.getLastName() : "");
                doctorNameField.setText((d != null) ? d.getFirstName() + " " + d.getLastName() : "");
                nurseNameField.setText((n != null) ? n.getFirstName() + " " + n.getLastName() : "");
                diagnosisField.setText(newSel.getDiagnosis());
                detailsField.setText(newSel.getTreatmentDetails());
                try {
                    issueDatePicker.setValue(LocalDate.parse(newSel.getIssueDate()));
                } catch (Exception ex) {
                    issueDatePicker.setValue(null);
                }
                try {
                    returnDatePicker.setValue(LocalDate.parse(newSel.getReturnDate()));
                } catch (Exception ex) {
                    returnDatePicker.setValue(null);
                }
            } else {
                patientNameField.clear();
                doctorNameField.clear();
                nurseNameField.clear();
                diagnosisField.clear();
                detailsField.clear();
                issueDatePicker.setValue(null);
                returnDatePicker.setValue(null);
            }
        });

        root.getChildren().addAll(searchRow, table, inputRow, buttonRow, messageLabel);

        return root;
    }
}