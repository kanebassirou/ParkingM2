package parking;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JavaFX GUI class separated from Logic.
 */
public class ParkingGUI {
    // UI Elements
    private Label spotsLabel;
    private ObservableList<String> parkedCarsList;
    private ListView<String> carsListView;
    private ObservableList<String> eventsList;
    private ListView<String> eventsListView;
    private ObservableList<String> waitingByGateList;
    private ListView<String> waitingByGateListView;
    
    @SuppressWarnings("unused")
    private Parking parking;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    public void setParking(Parking parking) {
        this.parking = parking;
    }

    public void start(Stage primaryStage) {
        primaryStage.setTitle("Simulateur de parking intelligent");

        // Top Status Section
        spotsLabel = new Label("Capacite du parking...");
        spotsLabel.setId("spots-label");
        HBox topBox = new HBox(spotsLabel);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(20));
        topBox.getStyleClass().add("header-box");

        // Left side: Waiting Cars By Gate
        VBox leftBox = new VBox(10);
        leftBox.setPadding(new Insets(15));
        Label gatesLabel = new Label("Voitures en attente par porte :");
        gatesLabel.getStyleClass().add("section-label");

        waitingByGateList = FXCollections.observableArrayList();
        waitingByGateListView = new ListView<>(waitingByGateList);
        waitingByGateListView.setPrefHeight(300);
        waitingByGateListView.setPrefWidth(260);
        leftBox.getChildren().addAll(gatesLabel, waitingByGateListView);

        // Center: Live Cars List Section
        VBox centerBox = new VBox(10);
        centerBox.setPadding(new Insets(15));
        Label insideLabel = new Label("Voitures actuellement garees :");
        insideLabel.getStyleClass().add("section-label");
        
        parkedCarsList = FXCollections.observableArrayList();
        carsListView = new ListView<>(parkedCarsList);
        carsListView.setPrefHeight(300);
        centerBox.getChildren().addAll(insideLabel, carsListView);

        // Right side: Logs Section
        VBox rightBox = new VBox(10);
        rightBox.setPadding(new Insets(15));
        Label eventsLabel = new Label("Journal des evenements :");
        eventsLabel.getStyleClass().add("section-label");
        
        eventsList = FXCollections.observableArrayList();
        eventsListView = new ListView<>(eventsList);
        eventsListView.setPrefHeight(300);
        eventsListView.setPrefWidth(300);
        rightBox.getChildren().addAll(eventsLabel, eventsListView);

        // Putting it together using BorderPane
        BorderPane root = new BorderPane();
        root.setTop(topBox);
        root.setLeft(leftBox);
        root.setCenter(centerBox);
        root.setRight(rightBox);
        root.getStyleClass().add("root-pane");

        Scene scene = new Scene(root, 1020, 450);
        
        // Attaching Modern Dark CSS Theme
        try {
            String cssUrl = getClass().getResource("/style.css").toExternalForm();
            scene.getStylesheets().add(cssUrl);
        } catch (Exception e) {
            System.err.println("Attention : style CSS introuvable, style par defaut applique.");
        }

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public void updateAvailableSpots(int available, int capacity) {
        spotsLabel.setText("Places libres : " + available + " / " + capacity);
        if (available == 0) {
            spotsLabel.setStyle("-fx-text-fill: #ff4757;"); // Red emphasis on Full Capacity
        } else {
            spotsLabel.setStyle("-fx-text-fill: #2ed573;"); // Green emphasis on Free Capacity
        }
    }

    public void addCarToList(String carName) {
        parkedCarsList.add(carName);
    }

    public void removeCarFromList(String carName) {
        parkedCarsList.remove(carName);
    }

    public void addEventLog(String eventMsg) {
        String time = LocalTime.now().format(timeFormatter);
        eventsList.add(0, "[" + time + "] " + eventMsg); 
        
        // Prevent list from growing indefinitely and taking huge memory
        if (eventsList.size() > 50) {
            eventsList.remove(eventsList.size() - 1);
        }
    }

    public void updateWaitingCarsByGate(Map<String, Integer> waitingByGate) {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : waitingByGate.entrySet()) {
            lines.add(entry.getKey() + " : " + entry.getValue() + " voiture(s)");
        }

        if (lines.isEmpty()) {
            lines.add("Aucune voiture en attente.");
        }

        waitingByGateList.setAll(lines);
    }
}
