import java.io.*;
import java.util.*;

// Inventory class (Serializable)
class Inventory implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Integer> rooms;

    public Inventory() {
        rooms = new HashMap<>();
        rooms.put("Single", 5);
        rooms.put("Double", 3);
        rooms.put("Suite", 2);
    }

    public Map<String, Integer> getRooms() {
        return rooms;
    }

    public void display() {
        System.out.println("\nCurrent Inventory:");
        System.out.println("Single: " + rooms.get("Single"));
        System.out.println("Double: " + rooms.get("Double"));
        System.out.println("Suite: " + rooms.get("Suite"));
    }
}

// Persistence Service
class PersistenceService {
    private static final String FILE_NAME = "inventory.dat";

    public static void save(Inventory inventory) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(FILE_NAME))) {

            oos.writeObject(inventory);
            System.out.println("Inventory saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving inventory.");
        }
    }

    public static Inventory load() {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(FILE_NAME))) {

            return (Inventory) ois.readObject();

        } catch (Exception e) {
            System.out.println("No valid inventory data found. Starting fresh.");
            return new Inventory();
        }
    }
}

// Main Class
public class BookMyStayApp {
    public static void main(String[] args) {

        System.out.println("System Recovery");

        // Load persisted data
        Inventory inventory = PersistenceService.load();

        // Display current state
        inventory.display();

        // Save state before exit
        PersistenceService.save(inventory);
    }
}