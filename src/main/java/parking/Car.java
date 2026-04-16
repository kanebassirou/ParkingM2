package parking;

/**
 * Thread class simulating a concurrent car accessing the parking.
 */
public class Car extends Thread {
    private final Parking parking;
    private final String carName;
    private final String gateName;

    public Car(int id, String gateName, Parking parking) {
        super("Voiture " + id);
        this.carName = "Voiture " + id;
        this.gateName = gateName;
        this.parking = parking;
    }

    public String getCarName() {
        return carName;
    }

    public String getGateName() {
        return gateName;
    }

    @Override
    public void run() {
        try {
            // Wait, receive permit, and enter parking
            parking.enter(this);
            
            // Random duration inside the parking (2 to 6 seconds)
            long timeInside = (long) (Math.random() * 4000 + 2000);
            Thread.sleep(timeInside);
            
            // Releasing the permit and leaving
            parking.leave(this);
            
        } catch (InterruptedException e) {
            System.err.println(getCarName() + " a ete interrompue de maniere inattendue.");
            Thread.currentThread().interrupt();
        }
    }
}
