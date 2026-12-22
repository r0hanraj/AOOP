import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * StayEase - Hotel Management System for Online Room Booking and Guest Services
 * Interactive Console Entry Point supporting:
 *   1. Administrator Portal
 *   2. Guest / Receptionist Portal
 *   3. Automated End-to-End AOOP Demo (ideal for viva & quick grading)
 */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        HotelRegistry registry = HotelRegistry.getInstance();
        FileStorageService storage = new FileStorageService("data");
        HotelService service = new HotelService(registry, storage);

        System.out.println("============================================================");
        System.out.println("   STAYEASE - Hotel Management & Online Booking System");
        System.out.println("   Advanced Object-Oriented Programming (Java)");
        System.out.println("============================================================");

        boolean running = true;
        while (running) {
            System.out.println("\nSelect Role / Mode:");
            System.out.println("  1. Administrator Portal");
            System.out.println("  2. Guest / Receptionist Portal");
            System.out.println("  3. Run Automated End-to-End Demo");
            System.out.println("  0. Exit");
            System.out.print("Enter choice: ");
            String choice = SCANNER.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> adminMenu(service);
                    case "2" -> receptionistMenu(service);
                    case "3" -> runAutomatedDemo(service);
                    case "0" -> {
                        System.out.println("Thank you for using StayEase. All records saved to data/.");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (StayEaseException | DateTimeParseException | IllegalArgumentException ex) {
                System.out.println("[ERROR] " + ex.getMessage());
            }
        }
    }

    private static void adminMenu(HotelService service) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- ADMINISTRATOR PORTAL ---");
            System.out.println("  1. View All Rooms");
            System.out.println("  2. Add New Room");
            System.out.println("  3. Update Room Rate");
            System.out.println("  4. Toggle Room Maintenance");
            System.out.println("  5. View Staff List");
            System.out.println("  6. Add Staff Member");
            System.out.println("  7. View Operational Report & Invoices");
            System.out.println("  0. Back to Main Menu");
            System.out.print("Choice: ");
            String choice = SCANNER.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.println("\n--- Rooms ---");
                        service.getAllRooms().forEach(System.out::println);
                    }
                    case "2" -> {
                        System.out.print("Room Number (e.g., 103): ");
                        String num = SCANNER.nextLine().trim();
                        System.out.print("Category (STANDARD / DELUXE / SUITE): ");
                        RoomType type = RoomType.valueOf(SCANNER.nextLine().trim().toUpperCase());
                        System.out.print("Base Rate per Night (INR): ");
                        double rate = Double.parseDouble(SCANNER.nextLine().trim());
                        Room created = service.addRoom(type, num, rate);
                        System.out.println("[OK] Added: " + created);
                    }
                    case "3" -> {
                        System.out.print("Room Number: ");
                        String num = SCANNER.nextLine().trim();
                        System.out.print("New Base Rate (INR): ");
                        double rate = Double.parseDouble(SCANNER.nextLine().trim());
                        service.updateRoomRate(num, rate);
                        System.out.println("[OK] Rate updated for Room " + num.toUpperCase());
                    }
                    case "4" -> {
                        System.out.print("Room Number: ");
                        String num = SCANNER.nextLine().trim();
                        System.out.print("Set Under Maintenance? (true/false): ");
                        boolean flag = Boolean.parseBoolean(SCANNER.nextLine().trim());
                        service.setRoomMaintenance(num, flag);
                        System.out.println("[OK] Maintenance flag updated for Room " + num.toUpperCase());
                    }
                    case "5" -> {
                        System.out.println("\n--- Staff ---");
                        service.getAllStaff().forEach(System.out::println);
                    }
                    case "6" -> {
                        System.out.print("Staff Name: ");
                        String name = SCANNER.nextLine().trim();
                        System.out.print("Role (e.g., Receptionist, Chef): ");
                        String role = SCANNER.nextLine().trim();
                        System.out.print("Shift (Morning / Day / Night): ");
                        String shift = SCANNER.nextLine().trim();
                        Staff added = service.addStaff(name, role, shift);
                        System.out.println("[OK] Staff Added: " + added);
                    }
                    case "7" -> {
                        System.out.println(service.generateOperationalReport());
                        if (!service.getAllInvoices().isEmpty()) {
                            System.out.println("--- Billing History ---");
                            service.getAllInvoices().forEach(System.out::println);
                        }
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (StayEaseException | IllegalArgumentException ex) {
                System.out.println("[ERROR] " + ex.getMessage());
            }
        }
    }

    private static void receptionistMenu(HotelService service) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- GUEST / RECEPTIONIST PORTAL ---");
            System.out.println("  1. Search Available Rooms");
            System.out.println("  2. Register Guest");
            System.out.println("  3. Create Reservation");
            System.out.println("  4. View All Reservations");
            System.out.println("  5. Cancel Reservation");
            System.out.println("  6. Guest Check-In");
            System.out.println("  7. Guest Check-Out & Generate Invoice");
            System.out.println("  0. Back to Main Menu");
            System.out.print("Choice: ");
            String choice = SCANNER.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        DateRange range = readDateRange();
                        System.out.print("Filter by RoomType (STANDARD/DELUXE/SUITE or leave blank for ALL): ");
                        String rawType = SCANNER.nextLine().trim();
                        RoomType filter = rawType.isEmpty() ? null : RoomType.valueOf(rawType.toUpperCase());
                        List<Room> available = service.searchAvailableRooms(range, filter);
                        if (available.isEmpty()) {
                            System.out.println("No rooms available for " + range);
                        } else {
                            System.out.println("\nAvailable Rooms for " + range + ":");
                            for (Room r : available) {
                                System.out.printf("  %s | Est. Total (%d nights incl. GST): INR %.2f%n",
                                        r, range.getNights(), r.calculateTariff(range.getNights()));
                            }
                        }
                    }
                    case "2" -> {
                        System.out.print("Guest Full Name: ");
                        String name = SCANNER.nextLine().trim();
                        System.out.print("Phone Number: ");
                        String phone = SCANNER.nextLine().trim();
                        System.out.print("Email Address: ");
                        String email = SCANNER.nextLine().trim();
                        Guest g = service.registerGuest(name, phone, email);
                        System.out.println("[OK] Registered Guest: " + g);
                    }
                    case "3" -> {
                        System.out.print("Guest ID (e.g., G001): ");
                        String gid = SCANNER.nextLine().trim();
                        System.out.print("Room Number (e.g., 101): ");
                        String roomNum = SCANNER.nextLine().trim();
                        DateRange range = readDateRange();
                        Reservation res = service.createReservation(gid, roomNum, range);
                        System.out.println("[OK] Reservation Confirmed: " + res);
                    }
                    case "4" -> {
                        System.out.println("\n--- Reservations ---");
                        if (service.getAllReservations().isEmpty()) {
                            System.out.println("No reservations found.");
                        } else {
                            service.getAllReservations().forEach(System.out::println);
                        }
                    }
                    case "5" -> {
                        System.out.print("Reservation ID to cancel: ");
                        String resId = SCANNER.nextLine().trim();
                        service.cancelReservation(resId);
                        System.out.println("[OK] Reservation " + resId.toUpperCase() + " cancelled.");
                    }
                    case "6" -> {
                        System.out.print("Reservation ID to check in: ");
                        String resId = SCANNER.nextLine().trim();
                        service.checkIn(resId);
                        System.out.println("[OK] Guest checked in for " + resId.toUpperCase());
                    }
                    case "7" -> {
                        System.out.print("Reservation ID to check out: ");
                        String resId = SCANNER.nextLine().trim();
                        System.out.print("Extra Guest Service Charges (Room service / Spa / Laundry in INR): ");
                        double extras = Double.parseDouble(SCANNER.nextLine().trim());
                        System.out.print("Payment Mode (CASH / CARD / UPI): ");
                        String mode = SCANNER.nextLine().trim();
                        service.checkOutAndGenerateInvoice(resId, extras, mode);
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (StayEaseException | DateTimeParseException | IllegalArgumentException ex) {
                System.out.println("[ERROR] " + ex.getMessage());
            }
        }
    }

    private static DateRange readDateRange() {
        System.out.print("Check-in Date (YYYY-MM-DD): ");
        LocalDate in = LocalDate.parse(SCANNER.nextLine().trim());
        System.out.print("Check-out Date (YYYY-MM-DD): ");
        LocalDate out = LocalDate.parse(SCANNER.nextLine().trim());
        return new DateRange(in, out);
    }

    /**
     * Automated demo showcasing every AOOP principle, validation rule, and workflow in StayEase.
     */
    private static void runAutomatedDemo(HotelService service) {
        System.out.println("\n============================================================");
        System.out.println("   RUNNING AUTOMATED STAYEASE DEMO");
        System.out.println("============================================================");

        // 1. Register guests
        Guest g1 = service.registerGuest("Aarav Sharma", "+919876543210", "aarav.sharma@example.com");
        Guest g2 = service.registerGuest("Priya Menon", "+919123456789", "priya.menon@example.com");
        System.out.println("[1] Guests registered:\n    " + g1 + "\n    " + g2);

        // 2. Search available rooms & demonstrate Polymorphism in tariff calculation
        DateRange stay1 = new DateRange(LocalDate.now().plusDays(10), LocalDate.now().plusDays(13));
        List<Room> available = service.searchAvailableRooms(stay1, null);
        System.out.println("\n[2] Available rooms for " + stay1 + " (" + available.size() + " found):");
        for (Room r : available) {
            System.out.printf("    %s -> 3-night tariff: INR %.2f%n",
                    r.getRoomNumber() + " (" + r.getRoomType() + ")",
                    r.calculateTariff(stay1.getNights()));
        }

        // 3. Book a Deluxe Room (201) and a Suite Room (301)
        Reservation resDeluxe = service.createReservation(g1.getGuestId(), "201", stay1);
        Reservation resSuite = service.createReservation(g2.getGuestId(), "301", stay1);
        System.out.println("\n[3] Confirmed reservations:\n    " + resDeluxe + "\n    " + resSuite);

        // 4. Overlap prevention check (should throw RoomNotAvailableException)
        System.out.println("\n[4] Testing overlap prevention on Room 201:");
        DateRange overlapping = new DateRange(LocalDate.now().plusDays(11), LocalDate.now().plusDays(14));
        try {
            service.createReservation(g2.getGuestId(), "201", overlapping);
        } catch (RoomNotAvailableException ex) {
            System.out.println("    [BLOCKED as expected] " + ex.getMessage());
        }

        // 5. Invalid date range check
        System.out.println("\n[5] Testing invalid date range validation:");
        try {
            new DateRange(LocalDate.now().plusDays(5), LocalDate.now().plusDays(3));
        } catch (InvalidDateRangeException ex) {
            System.out.println("    [BLOCKED as expected] " + ex.getMessage());
        }

        // 6. Check-in, attempt illegal cancellation after check-in, then Check-out & Invoice
        System.out.println("\n[6] Stay Management (Check-In -> Blocked Cancel -> Check-Out & Billing):");
        service.checkIn(resDeluxe.getReservationId());
        System.out.println("    Checked in: " + resDeluxe.getReservationId());
        try {
            service.cancelReservation(resDeluxe.getReservationId());
        } catch (InvalidBookingStateException ex) {
            System.out.println("    [BLOCKED as expected] " + ex.getMessage());
        }
        service.checkOutAndGenerateInvoice(resDeluxe.getReservationId(), 850.00, "UPI");

        // 7. Cancel the second reservation cleanly before check-in
        service.cancelReservation(resSuite.getReservationId());
        System.out.println("[7] Cancelled reservation " + resSuite.getReservationId() + " prior to check-in.");

        // 8. Print Admin Operational Report
        System.out.println("\n[8] Admin Operational Report:");
        System.out.println(service.generateOperationalReport());
    }
}
