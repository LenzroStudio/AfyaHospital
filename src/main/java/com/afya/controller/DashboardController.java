package com.afya.controller;

import com.afya.dao.DoctorDAO;
import com.afya.dao.PatientDAO;
import com.afya.dao.NurseDAO;
import com.afya.dao.SupplyDAO;
import com.afya.dao.TreatmentDAO;
import com.afya.dao.SupplyUsageDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.chart.*;
import javafx.stage.Stage;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    private Button activeButton;
    private Map<String, Button> buttonMap = new HashMap<>();

    public void showDashboard(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #23272f;");

        // Sidebar
        VBox sidebar = new VBox(18);
        sidebar.setStyle(
                "-fx-padding: 36 8 36 8; -fx-background-color: #20232a; -fx-pref-width: 210; -fx-alignment: top-center;");
        sidebar.setMinHeight(800);

        // Sidebar buttons
        Button dashboardBtn = sidebarButton("Dashboard");
        Button patientBtn = sidebarButton("Patients");
        Button doctorBtn = sidebarButton("Doctors");
        Button nurseBtn = sidebarButton("Nurses");
        Button supplyBtn = sidebarButton("Supplies");
        Button treatmentBtn = sidebarButton("Treatments");
        Button reportBtn = sidebarButton("Reports");
        Button supplyUsageBtn = sidebarButton("Supply Usage");
        Button logoutBtn = sidebarButton("Logout");

        buttonMap.put("Dashboard", dashboardBtn);
        buttonMap.put("Patients", patientBtn);
        buttonMap.put("Doctors", doctorBtn);
        buttonMap.put("Nurses", nurseBtn);
        buttonMap.put("Supplies", supplyBtn);
        buttonMap.put("Treatments", treatmentBtn);
        buttonMap.put("Reports", reportBtn);
        buttonMap.put("Supply Usage", supplyUsageBtn);
        buttonMap.put("Logout", logoutBtn);

        sidebar.getChildren().addAll(dashboardBtn, patientBtn, doctorBtn, nurseBtn, supplyBtn, treatmentBtn, reportBtn,
                supplyUsageBtn, logoutBtn);

        // Header
        HBox header = new HBox(18);
        header.setStyle("-fx-background-color: #fff; -fx-padding: 22 38 22 38; -fx-alignment: center-left;");
        header.setMinHeight(70);

        ImageView logoImage = new ImageView();
        try {
            Image logo = new Image(getClass().getResourceAsStream("/images/logo.png"));
            logoImage.setImage(logo);
            logoImage.setFitWidth(40);
            logoImage.setPreserveRatio(true);
        } catch (Exception e) {
        }

        VBox titleBox = new VBox(2);
        Label hospitalName = new Label("Afya Hospital Management System");
        hospitalName.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #23272f;");
        Label welcome = new Label("Welcome, Hospital Admin!");
        welcome.setStyle("-fx-font-size: 15px; -fx-text-fill: #555;");
        titleBox.getChildren().addAll(hospitalName, welcome);

        header.getChildren().addAll(logoImage, titleBox);

        // MainView with cards and analytics
        StackPane mainView = new StackPane();
        mainView.setStyle("-fx-background-color: #f7faff;");
        mainView.setPadding(new Insets(40, 36, 36, 36));

        VBox dashboardCards = createDashboardCards(mainView, primaryStage);

        mainView.getChildren().setAll(dashboardCards);
        setActiveButton(dashboardBtn);

        // Button navigation
        dashboardBtn.setOnAction(e -> {
            mainView.getChildren().setAll(createDashboardCards(mainView, primaryStage));
            setActiveButton(dashboardBtn);
        });
        patientBtn.setOnAction(e -> {
            PatientController pc = new PatientController();
            mainView.getChildren().setAll(pc.getPatientManagementView(primaryStage, mainView));
            setActiveButton(patientBtn);
        });
        doctorBtn.setOnAction(e -> {
            DoctorController dc = new DoctorController();
            mainView.getChildren().setAll(dc.getDoctorManagementView(primaryStage, mainView));
            setActiveButton(doctorBtn);
        });
        nurseBtn.setOnAction(e -> {
            NurseController nc = new NurseController();
            mainView.getChildren().setAll(nc.getNurseManagementView(primaryStage, mainView));
            setActiveButton(nurseBtn);
        });
        supplyBtn.setOnAction(e -> {
            SupplyController sc = new SupplyController();
            mainView.getChildren().setAll(sc.getSupplyManagementView(primaryStage, mainView));
            setActiveButton(supplyBtn);
        });
        treatmentBtn.setOnAction(e -> {
            TreatmentController tc = new TreatmentController();
            mainView.getChildren().setAll(tc.getTreatmentManagementView(primaryStage, mainView));
            setActiveButton(treatmentBtn);
        });
        reportBtn.setOnAction(e -> {
            ReportController rc = new ReportController();
            mainView.getChildren().setAll(rc.getReportsView(primaryStage, mainView));
            setActiveButton(reportBtn);
        });
        supplyUsageBtn.setOnAction(e -> {
            SupplyUsageController suc = new SupplyUsageController();
            mainView.getChildren().setAll(suc.getSupplyUsageView(primaryStage, mainView));
            setActiveButton(supplyUsageBtn);
        });
        logoutBtn.setOnAction(e -> {
            LoginController login = new LoginController();
            login.showLogin(primaryStage);
        });

        // Assemble layout
        root.setLeft(sidebar);
        root.setTop(header);
        root.setCenter(mainView);

        Scene scene = new Scene(root, 1600, 900);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Afya HMS - Dashboard");
        primaryStage.setMaximized(true); // FULL SCREEN
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    private void setActiveButton(Button btn) {
        if (activeButton != null) {
            activeButton.setStyle(sidebarButtonStyle(false));
        }
        btn.setStyle(sidebarButtonStyle(true));
        activeButton = btn;
    }

    private Button sidebarButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(sidebarButtonStyle(false));
        return btn;
    }

    private String sidebarButtonStyle(boolean active) {
        return "-fx-background-radius: 6; " +
                (active ? "-fx-background-color: #1976d2;" : "-fx-background-color: transparent;") +
                "-fx-text-fill: " + (active ? "#fff;" : "#aaa;") +
                "-fx-font-size: 15px; -fx-padding: 10 22 10 12;";
    }

    // Dashboard cards with REAL DB DATA
    private VBox createDashboardCards(StackPane mainView, Stage primaryStage) {
        VBox dashboardCards = new VBox(28);
        dashboardCards.setAlignment(Pos.TOP_LEFT);

        // Get REAL counts from DB
        int doctorCount = DoctorDAO.getAllDoctors().size();
        int patientCount = PatientDAO.getAllPatients().size();
        int nurseCount = NurseDAO.getAllNurses().size();
        int supplyCount = SupplyDAO.getAllSupplies().size();
        int treatmentCount = TreatmentDAO.getAllTreatments().size();
        int usageCount = SupplyUsageDAO.getAllUsages().size();
        // You can add or change these as needed

        GridPane cardsGrid = new GridPane();
        cardsGrid.setHgap(24);
        cardsGrid.setVgap(24);

        cardsGrid.add(dashboardCard("Doctors", String.valueOf(doctorCount), Color.web("#0097a7"), () -> {
            DoctorController dc = new DoctorController();
            mainView.getChildren().setAll(dc.getDoctorManagementView(primaryStage, mainView));
            setActiveButton(buttonMap.get("Doctors"));
        }), 0, 0);
        cardsGrid.add(dashboardCard("Patients", String.valueOf(patientCount), Color.web("#43a047"), () -> {
            PatientController pc = new PatientController();
            mainView.getChildren().setAll(pc.getPatientManagementView(primaryStage, mainView));
            setActiveButton(buttonMap.get("Patients"));
        }), 1, 0);
        cardsGrid.add(dashboardCard("Treatments", String.valueOf(treatmentCount), Color.web("#fbc02d"), () -> {
            TreatmentController tc = new TreatmentController();
            mainView.getChildren().setAll(tc.getTreatmentManagementView(primaryStage, mainView));
            setActiveButton(buttonMap.get("Treatments"));
        }), 2, 0);
        cardsGrid.add(dashboardCard("Supplies", String.valueOf(supplyCount), Color.web("#e53935"), () -> {
            SupplyController sc = new SupplyController();
            mainView.getChildren().setAll(sc.getSupplyManagementView(primaryStage, mainView));
            setActiveButton(buttonMap.get("Supplies"));
        }), 3, 0);
        cardsGrid.add(dashboardCard("Reports", "-", Color.web("#0097a7"), () -> {
            ReportController rc = new ReportController();
            mainView.getChildren().setAll(rc.getReportsView(primaryStage, mainView));
            setActiveButton(buttonMap.get("Reports"));
        }), 0, 1);
        cardsGrid.add(dashboardCard("Nurses", String.valueOf(nurseCount), Color.web("#43a047"), () -> {
            NurseController nc = new NurseController();
            mainView.getChildren().setAll(nc.getNurseManagementView(primaryStage, mainView));
            setActiveButton(buttonMap.get("Nurses"));
        }), 1, 1);
        cardsGrid.add(dashboardCard("Usage Log", String.valueOf(usageCount), Color.web("#fbc02d"), () -> {
            SupplyUsageController suc = new SupplyUsageController();
            mainView.getChildren().setAll(suc.getSupplyUsageView(primaryStage, mainView));
            setActiveButton(buttonMap.get("Supply Usage"));
        }), 2, 1);

        dashboardCards.getChildren().addAll(new Label("Dashboard") {
            {
                setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #23272f; -fx-padding: 0 0 10 0;");
            }
        }, cardsGrid);

        // Analytics Section: REAL BarChart and PieChart
        VBox analyticsSection = new VBox(18);
        analyticsSection.setAlignment(Pos.TOP_LEFT);

        // Example BarChart: Treatments per Doctor
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Treatments per Doctor");
        xAxis.setLabel("Doctor");
        yAxis.setLabel("Treatments");

        Map<String, Long> treatmentsPerDoctor = TreatmentDAO.getAllTreatments().stream()
                .collect(Collectors.groupingBy(
                        t -> {
                            var d = DoctorDAO.getDoctorById(t.getDoctorId());
                            return d != null ? (d.getFirstName() + " " + d.getLastName()) : "Unknown";
                        },
                        Collectors.counting()));

        XYChart.Series<String, Number> barSeries = new XYChart.Series<>();
        treatmentsPerDoctor.forEach((doc, count) -> {
            barSeries.getData().add(new XYChart.Data<>(doc, count));
        });
        barChart.getData().add(barSeries);

        // Example PieChart: Patient Gender Distribution
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Patient Gender Distribution");
        Map<String, Long> genderCounts = PatientDAO.getAllPatients().stream()
                .collect(Collectors.groupingBy(
                        p -> p.getGender() != null ? p.getGender() : "Unknown",
                        Collectors.counting()));
        genderCounts.forEach((gender, count) -> {
            pieChart.getData().add(new PieChart.Data(gender, count));
        });

        analyticsSection.getChildren().addAll(barChart, pieChart);

        dashboardCards.getChildren().add(analyticsSection);

        return dashboardCards;
    }

    private VBox dashboardCard(String label, String number, Color color, Runnable onClick) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: " + toHex(color)
                + "; -fx-background-radius: 16; -fx-padding: 22 26 22 26; -fx-effect: dropshadow(gaussian, #aaa, 6,0,2,2);");
        Label numLbl = new Label(number);
        numLbl.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #fff;");
        Label labelLbl = new Label(label);
        labelLbl.setStyle("-fx-font-size: 17px; -fx-text-fill: #fff;");
        Button infoBtn = new Button("More Info ➜");
        infoBtn.setStyle(
                "-fx-font-size: 13px; -fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: #fff; -fx-background-radius: 8;");
        infoBtn.setOnAction(e -> onClick.run());
        card.getChildren().addAll(numLbl, labelLbl, infoBtn);
        card.setOnMouseClicked(e -> onClick.run());
        return card;
    }

    private String toHex(Color color) {
        return String.format("#%02x%02x%02x", (int) (color.getRed() * 255), (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }
}