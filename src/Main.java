import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<InventoryItem> warehouse = new ArrayList<>();
        ArrayList<Household> households = new ArrayList<>();
        int txCounter = 1;

        warehouse.add(new InventoryItem("INV-01", "Standard Food Pack", "Food", 50, "2027-12-01"));
        warehouse.add(new InventoryItem("INV-02", "Amlodipine 5mg", "Medicine", 12, "2028-06-15"));
        warehouse.add(new InventoryItem("INV-03", "Infant Formula Stage 1", "Nutrition", 8, "2027-04-10"));
        warehouse.add(new InventoryItem("INV-04", "Paracetamol 500mg", "Medicine", 30, "2025-01-01"));

        Household h1 = new Household(101, "Purok 2, Brgy. San Jose");
        h1.addMember(new GeneralResident("RES-01", "Juan Dela Cruz", 38));
        h1.addMember(new SeniorCitizen("RES-02", "Lola Maria Dela Cruz", 74, "Amlodipine 5mg"));
        h1.addMember(new Infant("RES-03", "Baby Mateo Dela Cruz", 4, "Infant Formula Stage 1"));
        households.add(h1);

        boolean running = true;
        while (running) {
            System.out.println("\n=== SWEEPRELIEF CONSOLE DISPATCH SYSTEM ===");
            System.out.println("1. View Warehouse Inventory");
            System.out.println("2. View Registered Households & Vulnerability Needs");
            System.out.println("3. Register New Household");
            System.out.println("4. Dispatch Targeted Relief to Household");
            System.out.println("5. Add New Warehouse Item");
            System.out.println("6. Exit");
            System.out.print("Select an option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        System.out.println("\n--- BARANGAY WAREHOUSE INVENTORY ---");
                        if (warehouse.isEmpty()) {
                            System.out.println("Warehouse inventory is currently empty.");
                        } else {
                            for (InventoryItem item : warehouse) {
                                String status = item.isExpired() ? "[EXPIRED]" : "[VALID]";
                                System.out.println(item.getItemId() + " | " + item.getItemName() +
                                        " | Qty: " + item.getStockQuantity() +
                                        " | Exp: " + item.getExpirationDate() + " " + status);
                            }
                        }
                        break;

                    case 2:
                        if (households.isEmpty()) {
                            System.out.println("No households registered yet.");
                        } else {
                            for (Household h : households) {
                                h.reviewHouseholdNeeds();
                            }
                        }
                        break;

                    case 3:
                        try {
                            System.out.print("Enter new Household ID (positive number): ");
                            int id = scanner.nextInt();
                            scanner.nextLine();
                            if (id <= 0) {
                                throw new IllegalArgumentException("Household ID must be a positive number!");
                            }
                            for (Household existing : households) {
                                if (existing.getHouseholdId() == id) {
                                    throw new IllegalArgumentException("Household ID #" + id + " is already registered!");
                                }
                            }

                            System.out.print("Enter Address: ");
                            String addr = scanner.nextLine().trim();
                            if (addr.isEmpty()) {
                                throw new IllegalArgumentException("Address cannot be blank!");
                            }

                            System.out.print("How many family members to register? ");
                            int count = scanner.nextInt();
                            scanner.nextLine();
                            if (count <= 0) {
                                throw new IllegalArgumentException("A household must have at least 1 member!");
                            }

                            Household newHouse = new Household(id, addr);

                            for (int i = 1; i <= count; i++) {
                                System.out.print("Member #" + i + " Type (1-General, 2-Senior Citizen, 3-Infant): ");
                                int type = scanner.nextInt();
                                scanner.nextLine();
                                if (type < 1 || type > 3) {
                                    throw new IllegalArgumentException("Invalid member type! Choose 1, 2, or 3 only.");
                                }

                                System.out.print("Full Name: ");
                                String name = scanner.nextLine().trim();
                                if (name.isEmpty()) {
                                    throw new IllegalArgumentException("Member name cannot be blank!");
                                }

                                System.out.print("Age (in years, or months if Infant): ");
                                int age = scanner.nextInt();
                                scanner.nextLine();
                                if (age < 0 || age > 130) {
                                    throw new IllegalArgumentException("Please enter a realistic age (0-130)!");
                                }

                                if (type == 2) {
                                    System.out.print("Required Maintenance Med (e.g., Losartan 50mg): ");
                                    String med = scanner.nextLine().trim();
                                    if (med.isEmpty()) {
                                        throw new IllegalArgumentException("Maintenance medicine cannot be blank!");
                                    }
                                    newHouse.addMember(new SeniorCitizen("RES-" + id + i, name, age, med));
                                } else if (type == 3) {
                                    System.out.print("Required Formula (e.g., Infant Formula Stage 1): ");
                                    String formula = scanner.nextLine().trim();
                                    if (formula.isEmpty()) {
                                        throw new IllegalArgumentException("Infant formula type cannot be blank!");
                                    }
                                    newHouse.addMember(new Infant("RES-" + id + i, name, age, formula));
                                } else {
                                    newHouse.addMember(new GeneralResident("RES-" + id + i, name, age));
                                }
                            }
                            households.add(newHouse);
                            System.out.println("Household #" + id + " registered successfully!");
                        } catch (InputMismatchException e) {
                            System.out.println("[INPUT ERROR] Invalid number entered! Household registration cancelled.");
                            scanner.nextLine();
                        } catch (IllegalArgumentException e) {
                            System.out.println("[VALIDATION ERROR] " + e.getMessage());
                        }
                        break;

                    case 4:
                        try {
                            System.out.print("Enter Household ID to receive aid: ");
                            int targetId = scanner.nextInt();
                            scanner.nextLine();

                            Household found = null;
                            for (Household h : households) {
                                if (h.getHouseholdId() == targetId) {
                                    found = h;
                                    break;
                                }
                            }

                            if (found == null) {
                                System.out.println("[NOT FOUND] Household ID #" + targetId + " does not exist.");
                            } else {
                                String txId = String.format("TXN-2026-%03d", txCounter++);
                                DistributionLog log = new DistributionLog(txId, found);
                                log.processDistribution(warehouse);
                            }
                        } catch (InputMismatchException e) {
                            System.out.println("[INPUT ERROR] Household ID must be a valid number!");
                            scanner.nextLine();
                        } catch (AlreadyClaimedException e) {
                            System.out.println("   [SECURITY BLOCK] " + e.getMessage());
                        }
                        break;

                    case 5:
                        try {
                            System.out.print("Enter Item ID (e.g., INV-05): ");
                            String itemId = scanner.nextLine().trim();
                            if (itemId.isEmpty()) {
                                throw new IllegalArgumentException("Item ID cannot be blank!");
                            }
                            for (InventoryItem existingItem : warehouse) {
                                if (existingItem.getItemId().equalsIgnoreCase(itemId)) {
                                                                        throw new IllegalArgumentException("Item ID " + itemId + " already exists in warehouse!");
                                }
                            }

                            System.out.print("Enter Item Name (e.g., Losartan 50mg): ");
                            String itemName = scanner.nextLine().trim();
                            if (itemName.isEmpty()) {
                                throw new IllegalArgumentException("Item name cannot be blank!");
                            }

                            System.out.print("Enter Category (Food / Medicine / Nutrition): ");
                            String category = scanner.nextLine().trim();
                            if (category.isEmpty()) {
                                throw new IllegalArgumentException("Category cannot be blank!");
                            }

                            System.out.print("Enter Stock Quantity: ");
                            int qty = scanner.nextInt();
                            scanner.nextLine();
                            if (qty <= 0) {
                                throw new IllegalArgumentException("Stock quantity must be greater than 0!");
                            }

                            System.out.print("Enter Expiration Date (YYYY-MM-DD): ");
                            String expDate = scanner.nextLine().trim();

                            warehouse.add(new InventoryItem(itemId, itemName, category, qty, expDate));
                            System.out.println(itemName + " added to warehouse inventory!");
                        } catch (DateTimeParseException e) {
                            System.out.println("[DATE ERROR] Invalid calendar date! Use YYYY-MM-DD format (e.g., 2028-05-15).");
                        } catch (InputMismatchException e) {
                            System.out.println("[INPUT ERROR] Stock quantity must be a valid whole number!");
                            scanner.nextLine();
                        } catch (IllegalArgumentException e) {
                            System.out.println("[VALIDATION ERROR] " + e.getMessage());
                        }
                        break;

                    case 6:
                        running = false;
                        System.out.println("Exiting SweepRelief System. Stay safe!");
                        break;

                    default:
                        System.out.println("[INVALID OPTION] Please choose a number from 1 to 6.");
                }
            } catch (InputMismatchException e) {
                System.out.println("[INPUT ERROR] Menu choice must be a number (1-6)!");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("[SYSTEM ERROR] Something went wrong: " + e.getMessage());
            }
        }
        scanner.close();
    }
}

                                    
