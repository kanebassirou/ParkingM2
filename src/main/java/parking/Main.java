package parking;

import javafx.application.Application;
import javafx.stage.Stage;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main application class acting as the entry point for both JavaFX and Logic.
 */
public class Main extends Application {
    private static final int CAPACITE_PARKING = 3;
    private static final int NOMBRE_PORTES = 3;

    @Override
    public void start(Stage primaryStage) {
        // Instantiate GUI
        ParkingGUI gui = new ParkingGUI();
        gui.start(primaryStage);

        // Parking de n places partage entre plusieurs portes
        Parking parking = new Parking(CAPACITE_PARKING, gui);
        gui.setParking(parking);

        AtomicInteger carIdGenerator = new AtomicInteger(1);

        // Chaque porte genere son propre flux de voitures
        for (int gateIndex = 1; gateIndex <= NOMBRE_PORTES; gateIndex++) {
            final String gateName = "Porte " + gateIndex;
            Thread gateThread = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    int carId = carIdGenerator.getAndIncrement();
                    Car car = new Car(carId, gateName, parking);
                    car.start();

                    try {
                        // Delai aleatoire entre deux voitures de la meme porte
                        Thread.sleep((long) (Math.random() * 1500 + 500));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "Thread-" + gateName.replace(' ', '-'));

            gateThread.setDaemon(true);
            gateThread.start();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
