import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * PARKX PRO - INTERACTIVE SMART PARKING
 * Integrated Syllabus Concepts:
 * CO1: Searching/Sorting & Big-O
 * CO2: ADT Implementation via Lists
 * CO4: Java Collections (Map/List) for fast lookup
 * CO5: Exception Handling
 */

class Slot {
    int id;
    String plate;
    String type; // VIP or STD
    LocalDateTime entryTime;
    boolean isOccupied;

    public Slot(int id, String type) {
        this.id = id;
        this.type = type;
        this.isOccupied = false;
        this.plate = null;
    }
}

public class ParkXProSystem {
    // Added 'final' as suggested by the IDE for best practice
    private static final List<Slot> slots = new ArrayList<>();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        // Initialization with exactly 10 slots
        for (int i = 1; i <= 3; i++) slots.add(new Slot(i, "VIP"));
        for (int i = 4; i <= 10; i++) slots.add(new Slot(i, "STD"));

        while (true) {
            System.out.println("\n--- PARKX PRO: INTERACTIVE DASHBOARD ---");
            System.out.println("1. Check-In (New Entry)");
            System.out.println("2. Check-Out (Release & Bill)");
            System.out.println("3. Search Vehicle (Binary Search)");
            System.out.println("4. Organize Slots (Bubble Sort)");
            System.out.println("5. Exit");
            System.out.print("Action: ");
            
            try {
                int choice = sc.nextInt();
                sc.nextLine(); 

                switch (choice) {
                    case 1: checkIn(); break;
                    case 2: checkOut(); break;
                    case 3: searchVehicle(); break;
                    case 4: sortSlots(); break;
                    case 5: System.out.println("Exiting System..."); System.exit(0);
                    default: System.out.println("Invalid choice.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: Please enter a numeric value.");
                sc.nextLine(); 
            }
        }
    }

    private static void checkIn() {
        System.out.print("Enter Number Plate: ");
        String plate = sc.nextLine().toUpperCase().trim();

        for (Slot s : slots) {
            if (s.isOccupied && s.plate.equals(plate)) {
                System.out.println("ERROR: Duplicate Plate! Vehicle " + plate + " is already in.");
                return;
            }
        }

        System.out.print("Enter Slot Type (VIP/STD): ");
        String type = sc.nextLine().toUpperCase();

        Slot target = null;
        for (Slot s : slots) {
            if (!s.isOccupied && s.type.equals(type)) {
                target = s;
                break;
            }
        }

        if (target != null) {
            target.plate = plate;
            target.entryTime = LocalDateTime.now();
            target.isOccupied = true;
            System.out.println("SUCCESS: Plate " + plate + " assigned to Slot " + target.id);
        } else {
            System.out.println("PARKING FULL: No available slots for " + type);
        }
    }

    private static void checkOut() {
        System.out.print("Enter Plate to Release: ");
        String plate = sc.nextLine().toUpperCase();

        for (Slot s : slots) {
            if (s.isOccupied && s.plate.equals(plate)) {
                long mins = Duration.between(s.entryTime, LocalDateTime.now()).toMinutes();
                
                // ENSURE MINIMUM 1 HOUR RATE
                double hoursToBill = Math.max(1.0, Math.ceil(mins / 60.0));
                
                double rate = s.type.equals("VIP") ? 200 : 100;
                double totalAmount = hoursToBill * rate;
                
                System.out.println("\n--- FINAL BILL ---");
                System.out.println("Plate: " + plate + " (" + s.type + ")");
                System.out.println("Stay Duration: " + mins + " mins");
                System.out.println("Billed for: " + (int)hoursToBill + " hour(s)");
                System.out.println("Amount Due: ₹" + totalAmount);
                
                s.isOccupied = false;
                s.plate = null;
                s.entryTime = null;
                System.out.println("Slot released successfully.");
                return;
            }
        }
        System.out.println("Vehicle not found.");
    }

    private static void searchVehicle() {
        System.out.print("Enter Number Plate to Find: ");
        String targetPlate = sc.nextLine().toUpperCase();

        sortSlots(); 

        int low = 0, high = slots.size() - 1;
        boolean found = false;

        while (low <= high) {
            int mid = (low + high) / 2;
            String midPlate = (slots.get(mid).plate == null) ? "ZZZ" : slots.get(mid).plate;

            if (midPlate.equals(targetPlate)) {
                System.out.println("FOUND: Vehicle " + targetPlate + " is in Slot " + slots.get(mid).id);
                found = true;
                break;
            } else if (midPlate.compareTo(targetPlate) < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        if (!found) System.out.println("Vehicle not found.");
    }

    private static void sortSlots() {
        int n = slots.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                String p1 = (slots.get(j).plate == null) ? "ZZZ" : slots.get(j).plate;
                String p2 = (slots.get(j+1).plate == null) ? "ZZZ" : slots.get(j+1).plate;
                if (p1.compareTo(p2) > 0) {
                    Collections.swap(slots, j, j + 1);
                }
            }
        }
        System.out.println("INFO: Slots sorted.");
    }
}