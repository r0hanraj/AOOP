import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;

/**
 * File-Handling Persistence Layer.
 * Saves and loads Rooms, Guests, Staff, Reservations, and Invoices to CSV files
 * inside the local "data/" directory so records persist across application restarts.
 */
public class FileStorageService {
    private final Path dataDir;

    public FileStorageService(String directoryName) {
        this.dataDir = Paths.get(directoryName);
    }

    public void loadAll(HotelRegistry registry) {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
                return;
            }
            loadRooms(registry);
            loadGuests(registry);
            loadStaff(registry);
            loadReservations(registry);
            loadInvoices(registry);
        } catch (IOException ex) {
            System.out.println("[WARN] Could not load persisted data: " + ex.getMessage());
        }
    }

    public void saveAll(HotelRegistry registry) {
        try {
            Files.createDirectories(dataDir);
            saveRooms(registry);
            saveGuests(registry);
            saveStaff(registry);
            saveReservations(registry);
            saveInvoices(registry);
        } catch (IOException ex) {
            System.out.println("[WARN] Could not save persisted data: " + ex.getMessage());
        }
    }

    private void saveRooms(HotelRegistry reg) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(dataDir.resolve("rooms.csv")))) {
            for (Room r : reg.getRooms().values()) {
                pw.printf("%s,%s,%.2f,%b%n",
                        r.getRoomNumber(), r.getRoomType(), r.getBaseRatePerNight(), r.isUnderMaintenance());
            }
        }
    }

    private void loadRooms(HotelRegistry reg) throws IOException {
        Path p = dataDir.resolve("rooms.csv");
        if (!Files.exists(p)) return;
        for (String line : Files.readAllLines(p)) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",", -1);
            Room room = RoomFactory.createRoom(
                    RoomType.valueOf(parts[1]),
                    parts[0],
                    Double.parseDouble(parts[2]),
                    Boolean.parseBoolean(parts[3])
            );
            reg.getRooms().put(room.getRoomNumber(), room);
        }
    }

    private void saveGuests(HotelRegistry reg) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(dataDir.resolve("guests.csv")))) {
            for (Guest g : reg.getGuests().values()) {
                pw.printf("%s,%s,%s,%s%n", g.getGuestId(), g.getFullName(), g.getPhone(), g.getEmail());
            }
        }
    }

    private void loadGuests(HotelRegistry reg) throws IOException {
        Path p = dataDir.resolve("guests.csv");
        if (!Files.exists(p)) return;
        for (String line : Files.readAllLines(p)) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",", -1);
            Guest g = new Guest(parts[0], parts[1], parts[2], parts[3]);
            reg.getGuests().put(g.getGuestId(), g);
        }
    }

    private void saveStaff(HotelRegistry reg) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(dataDir.resolve("staff.csv")))) {
            for (Staff s : reg.getStaffMembers().values()) {
                pw.printf("%s,%s,%s,%s%n", s.getStaffId(), s.getName(), s.getRole(), s.getShift());
            }
        }
    }

    private void loadStaff(HotelRegistry reg) throws IOException {
        Path p = dataDir.resolve("staff.csv");
        if (!Files.exists(p)) return;
        for (String line : Files.readAllLines(p)) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",", -1);
            Staff s = new Staff(parts[0], parts[1], parts[2], parts[3]);
            reg.getStaffMembers().put(s.getStaffId(), s);
        }
    }

    private void saveReservations(HotelRegistry reg) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(dataDir.resolve("reservations.csv")))) {
            for (Reservation r : reg.getReservations().values()) {
                pw.printf("%s,%s,%s,%s,%s,%s%n",
                        r.getReservationId(), r.getGuestId(), r.getRoomNumber(),
                        r.getStayPeriod().getCheckIn(), r.getStayPeriod().getCheckOut(), r.getStatus());
            }
        }
    }

    private void loadReservations(HotelRegistry reg) throws IOException {
        Path p = dataDir.resolve("reservations.csv");
        if (!Files.exists(p)) return;
        for (String line : Files.readAllLines(p)) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",", -1);
            DateRange range = new DateRange(LocalDate.parse(parts[3]), LocalDate.parse(parts[4]));
            Reservation r = new Reservation(
                    parts[0], parts[1], parts[2], range, ReservationStatus.valueOf(parts[5]));
            reg.getReservations().put(r.getReservationId(), r);
        }
    }

    private void saveInvoices(HotelRegistry reg) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(dataDir.resolve("invoices.csv")))) {
            for (Invoice i : reg.getInvoices().values()) {
                pw.printf("%s,%s,%s,%s,%d,%.2f,%.2f,%s,%s%n",
                        i.getInvoiceId(), i.getReservationId(), i.getGuestId(), i.getRoomNumber(),
                        i.getNights(), i.getRoomTariffTotal(), i.getExtraServiceCharges(),
                        i.getPaymentMethod(), i.getIssuedDate());
            }
        }
    }

    private void loadInvoices(HotelRegistry reg) throws IOException {
        Path p = dataDir.resolve("invoices.csv");
        if (!Files.exists(p)) return;
        for (String line : Files.readAllLines(p)) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",", -1);
            Invoice inv = new Invoice(
                    parts[0], parts[1], parts[2], parts[3],
                    Integer.parseInt(parts[4]),
                    Double.parseDouble(parts[5]),
                    Double.parseDouble(parts[6]),
                    parts[7],
                    LocalDate.parse(parts[8])
            );
            reg.getInvoices().put(inv.getInvoiceId(), inv);
        }
    }
}
