package parking;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;

/**
 * The core logic of the parking simulation utilizing a Fair Semaphore.
 */
public class Parking {
    private final Semaphore spots;
    private final AtomicInteger carsInsideCounter;
    private final int capacity;
    private final ParkingGUI gui;
    private final ConcurrentHashMap<String, AtomicInteger> waitingByGate;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public Parking(int capacity, ParkingGUI gui) {
        this.capacity = capacity;
        // The 'true' parameter indicates a Fair semaphore (FIFO) preventing starvation
        this.spots = new Semaphore(capacity, true);
        this.carsInsideCounter = new AtomicInteger(0);
        this.gui = gui;
        this.waitingByGate = new ConcurrentHashMap<>();
        updateGUIAvailableSpots();
        updateGUIWaitingByGate();
    }

    /**
     * Called by a Car thread to request entry into the parking.
     */
    public void enter(Car car) throws InterruptedException {
        incrementWaitingForGate(car.getGateName());

        String reqMsg = car.getCarName() + " arrive par " + car.getGateName() + " et demande a entrer...";
        logEvent(reqMsg);
        
        // Safely update GUI on JavaFX Application Thread
        Platform.runLater(() -> gui.addEventLog(reqMsg));

        // Attempt to acquire permit. If full, the calling thread waits.
        try {
            spots.acquire();
        } catch (InterruptedException e) {
            decrementWaitingForGate(car.getGateName());
            throw e;
        }

        decrementWaitingForGate(car.getGateName());
        
        // Inside the parking...
        carsInsideCounter.incrementAndGet();
        String enterMsg = car.getCarName() + " est ENTREE dans le parking via " + car.getGateName() + ".";
        logEvent(enterMsg);
        
        Platform.runLater(() -> {
            gui.addCarToList(car.getCarName());
            gui.addEventLog(enterMsg);
        });
        
        updateGUIAvailableSpots();
    }

    /**
     * Called by a Car thread to leave the parking.
     */
    public void leave(Car car) {
        carsInsideCounter.decrementAndGet();
        String leaveMsg = car.getCarName() + " est SORTIE du parking.";
        logEvent(leaveMsg);
        
        Platform.runLater(() -> {
            gui.removeCarFromList(car.getCarName());
            gui.addEventLog(leaveMsg);
        });
        
        // Release permit allowing next waiting car to enter
        spots.release();
        updateGUIAvailableSpots();
    }

    private void updateGUIAvailableSpots() {
        int available = capacity - carsInsideCounter.get();
        if (gui != null) {
            Platform.runLater(() -> gui.updateAvailableSpots(available, capacity));
        }
    }

    private void incrementWaitingForGate(String gateName) {
        waitingByGate.computeIfAbsent(gateName, key -> new AtomicInteger(0)).incrementAndGet();
        updateGUIWaitingByGate();
    }

    private void decrementWaitingForGate(String gateName) {
        AtomicInteger gateCounter = waitingByGate.get(gateName);
        if (gateCounter != null) {
            gateCounter.updateAndGet(current -> Math.max(0, current - 1));
        }
        updateGUIWaitingByGate();
    }

    private void updateGUIWaitingByGate() {
        if (gui == null) {
            return;
        }

        Map<String, Integer> snapshot = new TreeMap<>();
        for (Map.Entry<String, AtomicInteger> entry : waitingByGate.entrySet()) {
            snapshot.put(entry.getKey(), entry.getValue().get());
        }

        Platform.runLater(() -> gui.updateWaitingCarsByGate(snapshot));
    }

    /**
     * Synchronized printing to standard output to avoid race conditions in logs.
     */
    private synchronized void logEvent(String message) {
        String timestamp = LocalTime.now().format(timeFormatter);
        System.out.println("[" + timestamp + "] " + message);
    }
}
