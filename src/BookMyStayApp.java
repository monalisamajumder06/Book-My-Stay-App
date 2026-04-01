import java.util.*;

// Reservation class
class Reservation {
    private String reservationId;
    private String roomType;

    public Reservation(String reservationId, String roomType) {
        this.reservationId = reservationId;
        this.roomType = roomType;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getRoomType() {
        return roomType;
    }
}

// Inventory Manager
class InventoryManager {
    private Map<String, Integer> inventory = new HashMap<>();

    public InventoryManager() {
        inventory.put("Single", 5);
        inventory.put("Double", 3);
        inventory.put("Suite", 2);
    }

    public void incrementRoom(String roomType) {
        inventory.put(roomType, inventory.get(roomType) + 1);
    }

    public int getAvailability(String roomType) {
        return inventory.get(roomType);
    }
}

// Cancellation Service
class CancellationService {

    private Stack<String> rollbackStack = new Stack<>();
    private Map<String, Reservation> activeBookings;

    public CancellationService(Map<String, Reservation> activeBookings) {
        this.activeBookings = activeBookings;
    }

    public void cancelBooking(String reservationId, InventoryManager inventory)
            throws Exception {

        // Validate existence
        if (!activeBookings.containsKey(reservationId)) {
            throw new Exception("Reservation not found or already cancelled.");
        }

        Reservation res = activeBookings.get(reservationId);

        // Push to rollback stack (LIFO)
        rollbackStack.push(reservationId);

        // Restore inventory
        inventory.incrementRoom(res.getRoomType());

        // Remove booking
        activeBookings.remove(reservationId);

        System.out.println("Booking canceled successfully. Inventory restored for room type: "
                + res.getRoomType());

        // Show rollback history
        System.out.println("\nRollback History (Most Recent First):");
        while (!rollbackStack.isEmpty()) {
            System.out.println("Released Reservation ID: " + rollbackStack.pop());
        }

        // Show updated availability
        System.out.println("\nUpdated " + res.getRoomType() +
                " Room Availability: " + inventory.getAvailability(res.getRoomType()));
    }
}

// Main Class
public class BookMyStayApp {
    public static void main(String[] args) {

        InventoryManager inventory = new InventoryManager();

        // Simulated active booking
        Map<String, Reservation> activeBookings = new HashMap<>();
        activeBookings.put("Single-1", new Reservation("Single-1", "Single"));

        CancellationService service = new CancellationService(activeBookings);

        try {
            System.out.println("Booking Cancellation\n");

            // Cancel booking
            service.cancelBooking("Single-1", inventory);

        } catch (Exception e) {
            System.out.println("Cancellation failed: " + e.getMessage());
        }
    }
}