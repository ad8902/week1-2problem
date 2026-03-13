import java.util.*;

class ParkingSpot {
    enum Status { EMPTY, OCCUPIED, DELETED }

    Status status;
    String licensePlate;
    long entryTime;

    ParkingSpot() {
        status = Status.EMPTY;
        licensePlate = null;
        entryTime = 0;
    }
}

class ParkingLot {

    private ParkingSpot[] spots;
    private int capacity;
    private int totalProbes;
    private int totalParked;

    public ParkingLot(int capacity) {
        this.capacity = capacity;
        spots = new ParkingSpot[capacity];
        for (int i = 0; i < capacity; i++) spots[i] = new ParkingSpot();
        totalProbes = 0;
        totalParked = 0;
    }

    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % capacity;
    }

    public String parkVehicle(String licensePlate) {
        int preferred = hash(licensePlate);
        int probes = 0;

        for (int i = 0; i < capacity; i++) {
            int idx = (preferred + i) % capacity;
            if (spots[idx].status == ParkingSpot.Status.EMPTY || spots[idx].status == ParkingSpot.Status.DELETED) {
                spots[idx].status = ParkingSpot.Status.OCCUPIED;
                spots[idx].licensePlate = licensePlate;
                spots[idx].entryTime = System.currentTimeMillis();
                totalProbes += probes;
                totalParked++;
                return "Assigned spot #" + idx + " (" + probes + " probe" + (probes != 1 ? "s" : "") + ")";
            } else {
                probes++;
            }
        }
        return "Parking Lot Full!";
    }

    public String exitVehicle(String licensePlate) {
        int preferred = hash(licensePlate);

        for (int i = 0; i < capacity; i++) {
            int idx = (preferred + i) % capacity;
            if (spots[idx].status == ParkingSpot.Status.OCCUPIED && licensePlate.equals(spots[idx].licensePlate)) {
                long durationMillis = System.currentTimeMillis() - spots[idx].entryTime;
                double hours = durationMillis / (1000.0 * 60 * 60);
                double fee = Math.ceil(hours) * 5.0; // $5 per hour
                spots[idx].status = ParkingSpot.Status.DELETED;
                spots[idx].licensePlate = null;
                spots[idx].entryTime = 0;
                totalParked--;
                return String.format("Spot #%d freed, Duration: %.2f h, Fee: $%.2f", idx, hours, fee);
            }
        }
        return "Vehicle not found!";
    }

    public void getStatistics() {
        int occupied = 0;
        for (ParkingSpot spot : spots) {
            if (spot.status == ParkingSpot.Status.OCCUPIED) occupied++;
        }
        double occupancy = (occupied * 100.0) / capacity;
        double avgProbes = totalParked == 0 ? 0 : (totalProbes * 1.0 / totalParked);
        System.out.printf("Occupancy: %.2f%%, Avg Probes: %.2f\n", occupancy, avgProbes);
    }

    public int findNearestAvailable() {
        for (int i = 0; i < capacity; i++) {
            if (spots[i].status == ParkingSpot.Status.EMPTY || spots[i].status == ParkingSpot.Status.DELETED) {
                return i;
            }
        }
        return -1; // full
    }
}

public class Q8 {

    public static void main(String[] args) throws InterruptedException {

        ParkingLot lot = new ParkingLot(500);

        System.out.println(lot.parkVehicle("ABC-1234"));
        System.out.println(lot.parkVehicle("ABC-1235"));
        System.out.println(lot.parkVehicle("XYZ-9999"));

        Thread.sleep(2000); // simulate parking duration

        System.out.println(lot.exitVehicle("ABC-1234"));

        lot.getStatistics();

        int nearest = lot.findNearestAvailable();
        System.out.println("Nearest available spot: " + nearest);
    }
}