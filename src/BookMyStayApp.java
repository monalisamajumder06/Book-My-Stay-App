import java.util.*;

// Reservation class
class Reservation {
    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String guestName, String roomType, String roomId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
}

// Thread-safe Inventory Manager
class InventoryManager {
    private Map<String, Integer> inventory = new HashMap<>();
    private Map<String, Integer> counters = new HashMap<>();

    public InventoryManager() {
        inventory.put("Single", 5);
        inventory.put("Double", 3);
        inventory.put("Suite", 2);

        counters.put("Single", 0);
        counters.put("Double", 0);
        counters.put("Suite", 0);
    }

    // Critical section
    public synchronized Reservation bookRoom(String guestName, String roomType) {
        if (inventory.get(roomType) <= 0) {
            return null;
        }

        int count = counters.get(roomType) + 1;
        counters.put(roomType, count);

        inventory.put(roomType, inventory.get(roomType) - 1);

        String roomId = roomType + "-" + count;

        return new Reservation(guestName, roomType, roomId);
    }

    public void printInventory() {
        System.out.println("\nRemaining Inventory:");
        System.out.println("Single: " + inventory.get("Single"));
        System.out.println("Double: " + inventory.get("Double"));
        System.out.println("Suite: " + inventory.get("Suite"));
    }
}

// Booking Task (Thread)
class BookingTask extends Thread {
    private String guestName;
    private String roomType;
    private InventoryManager inventory;

    public BookingTask(String guestName, String roomType, InventoryManager inventory) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.inventory = inventory;
    }

    @Override
    public void run() {
        Reservation res = inventory.bookRoom(guestName, roomType);

        if (res != null) {
            System.out.println("Booking confirmed for Guest: " + res.getGuestName()
                    + ", Room ID: " + res.getRoomId());
        } else {
            System.out.println("Booking failed for Guest: " + guestName);
        }
    }
}

// Main Class
public class BookMyStayApp {
    public static void main(String[] args) throws InterruptedException {

        System.out.println("Concurrent Booking Simulation\n");

        InventoryManager inventory = new InventoryManager();

        // Simulated concurrent bookings
        Thread t1 = new BookingTask("Abhi", "Single", inventory);
        Thread t2 = new BookingTask("Vanmathi", "Double", inventory);
        Thread t3 = new BookingTask("Kural", "Suite", inventory);
        Thread t4 = new BookingTask("Subha", "Single", inventory);

        // Start threads
        t1.start();
        t2.start();
        t3.start();
        t4.start();

        // Wait for all to finish
        t1.join();
        t2.join();
        t3.join();
        t4.join();

        // Print remaining inventory
        inventory.printInventory();
    }
}