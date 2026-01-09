import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

class BicycleRentalSystem {
    // Multidimensional ArrayList to store bicycle information: [name, make, type, availability]
    private List<Object[]> bicycles = new ArrayList<>();
    // Map to store users: key=userID, value=User object
    private Map<String, User> users = new HashMap<>();
    private Scanner scanner = new Scanner(System.in);

    class User {
        String name;
        List<Object[]> borrowedBicycles = new ArrayList<>();

        User(String name) {
            this.name = name;
        }
    }

    public static void main(String[] args) {
        BicycleRentalSystem system = new BicycleRentalSystem();
        system.run();
    }

    public void run() {
        while (true) {
            System.out.println("\n=== E-Hailing Bicycle Rental System ===");
            System.out.println("1. Add Bicycle");
            System.out.println("2. View All Bicycles");
            System.out.println("3. Register User");
            System.out.println("4. Borrow Bicycle");
            System.out.println("5. Return Bicycle");
            System.out.println("6. Display All Borrowed Bicycles");
            System.out.println("7. Search Bicycle");
            System.out.println("8. Exit");
            System.out.print("Enter your choice (1-8): ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    addBicycle();
                    break;
                case "2":
                    viewBicycles();
                    break;
                case "3":
                    registerUser();
                    break;
                case "4":
                    borrowBicycle();
                    break;
                case "5":
                    returnBicycle();
                    break;
                case "6":
                    displayBorrowedBicycles();
                    break;
                case "7":
                    searchBicycle();
                    break;
                case "8":
                    System.out.println("Thank you for using the system. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void addBicycle() {
        System.out.println("\n--- Add New Bicycle ---");
        System.out.print("Enter bicycle name: ");
        String name = scanner.nextLine();
        System.out.print("Enter bicycle make: ");
        String make = scanner.nextLine();
        System.out.print("Enter bicycle type: ");
        String type = scanner.nextLine();

        // Add to bicycles list with default availability true
        bicycles.add(new Object[]{name, make, type, true});
        System.out.println("Bicycle '" + name + "' added successfully!");
    }

    private void viewBicycles() {
        System.out.println("\n--- Available Bicycles ---");
        if (bicycles.isEmpty()) {
            System.out.println("No bicycles in the system.");
            return;
        }

        for (int i = 0; i < bicycles.size(); i++) {
            Object[] bike = bicycles.get(i);
            String status = (boolean) bike[3] ? "Available" : "Borrowed";
            System.out.printf("%d. %s (%s - %s) - %s%n", 
                i + 1, bike[0], bike[1], bike[2], status);
        }
    }

    private void registerUser() {
        System.out.println("\n--- Register User ---");
        System.out.print("Enter user name: ");
        String name = scanner.nextLine();
        System.out.print("Enter user ID: ");
        String id = scanner.nextLine();

        if (users.containsKey(id)) {
            System.out.println("User ID already exists!");
            return;
        }

        users.put(id, new User(name));
        System.out.println("User '" + name + "' registered successfully!");
    }

    private void borrowBicycle() {
        System.out.println("\n--- Borrow Bicycle ---");
        System.out.print("Enter your user ID: ");
        String userId = scanner.nextLine();

        if (!users.containsKey(userId)) {
            System.out.println("User not found. Please register first.");
            return;
        }

        User user = users.get(userId);

        if (user.borrowedBicycles.size() >= 2) {
            System.out.println("You have already borrowed the maximum of 2 bicycles.");
            return;
        }

        List<Object[]> availableBikes = new ArrayList<>();
        for (Object[] bike : bicycles) {
            if ((boolean) bike[3]) {
                availableBikes.add(bike);
            }
        }

        if (availableBikes.isEmpty()) {
            System.out.println("No bicycles available for borrowing.");
            return;
        }

        System.out.println("\nAvailable Bicycles:");
        for (int i = 0; i < availableBikes.size(); i++) {
            Object[] bike = availableBikes.get(i);
            System.out.printf("%d. %s (%s - %s)%n", i + 1, bike[0], bike[1], bike[2]);
        }

        System.out.print("Select bicycle to borrow (number): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine()) - 1;
            if (choice >= 0 && choice < availableBikes.size()) {
                Object[] selectedBike = availableBikes.get(choice);
                
                // Mark as borrowed
                for (Object[] bike : bicycles) {
                    if (bike[0].equals(selectedBike[0]) && bike[1].equals(selectedBike[1]) 
                        && bike[2].equals(selectedBike[2])) {
                        bike[3] = false;
                        break;
                    }
                }
                
                user.borrowedBicycles.add(selectedBike);
                System.out.println("You have successfully borrowed '" + selectedBike[0] + "'");
            } else {
                System.out.println("Invalid selection.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private void returnBicycle() {
        System.out.println("\n--- Return Bicycle ---");
        System.out.print("Enter your user ID: ");
        String userId = scanner.nextLine();

        if (!users.containsKey(userId)) {
            System.out.println("User not found.");
            return;
        }

        User user = users.get(userId);

        if (user.borrowedBicycles.isEmpty()) {
            System.out.println("You have no bicycles to return.");
            return;
        }

        System.out.println("\nYour Borrowed Bicycles:");
        for (int i = 0; i < user.borrowedBicycles.size(); i++) {
            Object[] bike = user.borrowedBicycles.get(i);
            System.out.printf("%d. %s (%s - %s)%n", i + 1, bike[0], bike[1], bike[2]);
        }

        System.out.print("Select bicycle to return (number): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine()) - 1;
            if (choice >= 0 && choice < user.borrowedBicycles.size()) {
                Object[] returnedBike = user.borrowedBicycles.remove(choice);
                
                // Mark as available
                for (Object[] bike : bicycles) {
                    if (bike[0].equals(returnedBike[0]) && bike[1].equals(returnedBike[1]) 
                        && bike[2].equals(returnedBike[2])) {
                        bike[3] = true;
                        break;
                    }
                }
                
                System.out.println("You have successfully returned '" + returnedBike[0] + "'");
            } else {
                System.out.println("Invalid selection.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private void displayBorrowedBicycles() {
        System.out.println("\n--- Borrowed Bicycles ---");
        if (users.isEmpty()) {
            System.out.println("No users in the system.");
            return;
        }

        boolean anyBorrowed = false;
        for (Map.Entry<String, User> entry : users.entrySet()) {
            User user = entry.getValue();
            if (!user.borrowedBicycles.isEmpty()) {
                anyBorrowed = true;
                System.out.printf("\nUser: %s (ID: %s)%n", user.name, entry.getKey());
                for (Object[] bike : user.borrowedBicycles) {
                    System.out.printf("- %s (%s - %s)%n", bike[0], bike[1], bike[2]);
                }
            }
        }

        if (!anyBorrowed) {
            System.out.println("No bicycles are currently borrowed.");
        }
    }

    private void searchBicycle() {
        System.out.println("\n--- Search Bicycle ---");
        System.out.print("Enter bicycle name or make to search: ");
        String searchTerm = scanner.nextLine().toLowerCase();

        boolean found = false;
        for (Object[] bike : bicycles) {
            if (((String) bike[0]).toLowerCase().contains(searchTerm) || 
                ((String) bike[1]).toLowerCase().contains(searchTerm)) {
                found = true;
                String status = (boolean) bike[3] ? "Available" : "Borrowed";
                System.out.printf("%s (%s - %s) - %s%n", bike[0], bike[1], bike[2], status);
            }
        }

        if (!found) {
            System.out.println("No matching bicycles found.");
        }
    }
}