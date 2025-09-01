package com.afya.controller;

import com.afya.dao.TreatmentDAO;
import com.afya.dao.DoctorDAO;
import com.afya.dao.PatientDAO;
import com.afya.dao.SupplyDAO;
import com.afya.dao.SupplyUsageDAO;
import com.afya.models.Treatment;
import com.afya.models.Doctor;
import com.afya.models.Patient;
import com.afya.models.Supply;
import com.afya.models.SupplyUsage;
import javafx.collections.FXCollections;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;
import java.util.*;
import java.util.stream.Collectors;

public class ReportController {

    public Pane getReportsView(Stage primaryStage, StackPane mainView) {
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-padding: 10;");

        // Tab 1: Sickness Trends (diagnosis count)
        Tab trendTab = new Tab("Sickness Trends");
        Map<String, Long> diagnosisTrends = TreatmentDAO.getAllTreatments().stream()
                .collect(Collectors.groupingBy(Treatment::getDiagnosis, Collectors.counting()));
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Diagnosis Trends");
        xAxis.setLabel("Diagnosis");
        yAxis.setLabel("Number of Cases");
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(40);
        barChart.setBarGap(10);
        barChart.setStyle("-fx-background-color: #f7faff;");
        diagnosisTrends.forEach((diagnosis, count) -> {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.getData().add(new XYChart.Data<>(diagnosis, count));
            barChart.getData().add(series);
        });

        VBox chartBox = new VBox(12,
                new Label("Sickness Trends Report") {
                    {
                        setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9;");
                    }
                },
                barChart);
        chartBox.setStyle(
                "-fx-padding: 32 24 24 24; -fx-background-color: #f7faff; -fx-border-radius: 14; -fx-background-radius: 14;");
        trendTab.setContent(chartBox);

        // Tab 2: Patient Treatment History (search by phone)
        Tab historyTab = new Tab("Patient Treatment History");
        VBox historyBox = new VBox(12);
        historyBox.setStyle(
                "-fx-padding: 32 24 24 24; -fx-background-color: #f7faff; -fx-border-radius: 14; -fx-background-radius: 14;");
        Label patientHistLabel = new Label("Search Patient by Phone");
        patientHistLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9;");
        HBox searchRow = new HBox(14);
        TextField phoneField = new TextField();
        phoneField.setPromptText("Enter Patient Phone...");
        Button searchBtn = new Button("Search");
        searchBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        searchRow.getChildren().addAll(phoneField, searchBtn);

        TableView<Treatment> historyTable = new TableView<>();
        historyTable.setPrefHeight(250);
        historyTable.getColumns().addAll(
                new TableColumn<Treatment, String>("ID") {
                    {
                        setCellValueFactory(
                                data -> new SimpleStringProperty(String.valueOf(data.getValue().getTreatmentId())));
                    }
                },
                new TableColumn<Treatment, String>("Diagnosis") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDiagnosis()));
                    }
                },
                new TableColumn<Treatment, String>("Details") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTreatmentDetails()));
                    }
                },
                new TableColumn<Treatment, String>("Doctor") {
                    {
                        setCellValueFactory(data -> {
                            Doctor d = DoctorDAO.getDoctorById(data.getValue().getDoctorId());
                            return new SimpleStringProperty(d != null ? d.getFirstName() + " " + d.getLastName() : "");
                        });
                    }
                },
                new TableColumn<Treatment, String>("Date") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIssueDate()));
                    }
                });

        searchBtn.setOnAction(e -> {
            String phoneVal = phoneField.getText().trim();
            Patient p = PatientDAO.getAllPatients().stream()
                    .filter(x -> x.getPhone().equals(phoneVal))
                    .findFirst().orElse(null);
            if (p != null) {
                List<Treatment> treatments = TreatmentDAO.getAllTreatments().stream()
                        .filter(t -> t.getPatientId() == p.getPatientId())
                        .collect(Collectors.toList());
                historyTable.setItems(FXCollections.observableArrayList(treatments));
            } else {
                historyTable.setItems(FXCollections.observableArrayList());
            }
        });
        historyBox.getChildren().addAll(patientHistLabel, searchRow, historyTable);
        historyTab.setContent(historyBox);

        // Tab 3: Patients Treated by Doctor (search by doctor id)
        Tab doctorTab = new Tab("Patients Treated by Doctor");
        VBox doctorBox = new VBox(12);
        doctorBox.setStyle(
                "-fx-padding: 32 24 24 24; -fx-background-color: #f7faff; -fx-border-radius: 14; -fx-background-radius: 14;");
        Label doctorLabel = new Label("Search Treatments by Doctor ID");
        doctorLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9;");
        HBox doctorSearchRow = new HBox(14);
        TextField doctorIdField = new TextField();
        doctorIdField.setPromptText("Enter Doctor ID...");
        Button doctorSearchBtn = new Button("Search");
        doctorSearchBtn.setStyle("-fx-background-color: #4285f4; -fx-text-fill: white; -fx-font-weight: bold;");
        doctorSearchRow.getChildren().addAll(doctorIdField, doctorSearchBtn);

        TableView<Treatment> doctorTable = new TableView<>();
        doctorTable.setPrefHeight(250);
        doctorTable.getColumns().addAll(
                new TableColumn<Treatment, String>("ID") {
                    {
                        setCellValueFactory(
                                data -> new SimpleStringProperty(String.valueOf(data.getValue().getTreatmentId())));
                    }
                },
                new TableColumn<Treatment, String>("Patient") {
                    {
                        setCellValueFactory(data -> {
                            Patient p = PatientDAO.getPatientById(data.getValue().getPatientId());
                            return new SimpleStringProperty(p != null ? p.getFirstName() + " " + p.getLastName() : "");
                        });
                    }
                },
                new TableColumn<Treatment, String>("Diagnosis") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDiagnosis()));
                    }
                },
                new TableColumn<Treatment, String>("Date") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIssueDate()));
                    }
                });
        doctorSearchBtn.setOnAction(e -> {
            final int doctorId;
            try {
                doctorId = Integer.parseInt(doctorIdField.getText().trim());
            } catch (Exception ex) {
                doctorTable.setItems(FXCollections.observableArrayList());
                return;
            }
            Doctor d = DoctorDAO.getDoctorById(doctorId);
            if (d != null) {
                List<Treatment> treatments = TreatmentDAO.getAllTreatments().stream()
                        .filter(t -> t.getDoctorId() == doctorId)
                        .collect(Collectors.toList());
                doctorTable.setItems(FXCollections.observableArrayList(treatments));
            } else {
                doctorTable.setItems(FXCollections.observableArrayList());
            }
        });
        doctorBox.getChildren().addAll(doctorLabel, doctorSearchRow, doctorTable);
        doctorTab.setContent(doctorBox);

        // Tab 4: Supplies Used (by category, usage count, staff count)
        Tab supplyTab = new Tab("Supplies Usage");
        VBox supplyBox = new VBox(12);
        supplyBox.setStyle(
                "-fx-padding: 32 24 24 24; -fx-background-color: #f7faff; -fx-border-radius: 14; -fx-background-radius: 14;");
        Label supplyLabel = new Label("Supplies Usage Report");
        supplyLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #8c3dd9;");
        TableView<Supply> supplyTable = new TableView<>();
        supplyTable.getColumns().addAll(
                new TableColumn<Supply, String>("Name") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
                    }
                },
                new TableColumn<Supply, String>("Category") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
                    }
                },
                new TableColumn<Supply, String>("Available") {
                    {
                        setCellValueFactory(data -> new SimpleStringProperty(
                                String.valueOf(data.getValue().getQuantityAvailable())));
                    }
                },
                new TableColumn<Supply, String>("Used") {
                    {
                        setCellValueFactory(data -> {
                            int id = data.getValue().getSupplyId();
                            int used = SupplyUsageDAO.getAllUsages().stream()
                                    .filter(u -> u.getSupplyId() == id)
                                    .mapToInt(SupplyUsage::getQuantityUsed).sum();
                            return new SimpleStringProperty(String.valueOf(used));
                        });
                    }
                },
                new TableColumn<Supply, String>("Staff Used") {
                    {
                        setCellValueFactory(data -> {
                            int id = data.getValue().getSupplyId();
                            Set<Integer> staff = SupplyUsageDAO.getAllUsages().stream()
                                    .filter(u -> u.getSupplyId() == id)
                                    .map(SupplyUsage::getUserId)
                                    .collect(Collectors.toSet());
                            return new SimpleStringProperty(String.valueOf(staff.size()));
                        });
                    }
                });
        supplyTable.setItems(FXCollections.observableArrayList(SupplyDAO.getAllSupplies()));
        supplyBox.getChildren().addAll(supplyLabel, supplyTable);
        supplyTab.setContent(supplyBox);

        tabPane.getTabs().addAll(trendTab, historyTab, doctorTab, supplyTab);

        VBox root = new VBox(new Label("Hospital Reports") {
            {
                setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #23272f; -fx-padding: 0 0 18 0;");
            }
        }, tabPane);
        root.setStyle("-fx-padding: 10; -fx-background-color: #f7faff;");

        return root;
    }
}