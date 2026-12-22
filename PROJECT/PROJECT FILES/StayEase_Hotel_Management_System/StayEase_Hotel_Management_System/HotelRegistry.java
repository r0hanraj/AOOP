import java.util.*;

/**
 * Singleton Design Pattern managing the central in-memory collections for StayEase.
 * Uses LinkedHashMap to preserve deterministic ordering and provide O(1) lookups.
 */
public final class HotelRegistry {
    private static volatile HotelRegistry instance;

    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final Map<String, Guest> guests = new LinkedHashMap<>();
    private final Map<String, Staff> staffMembers = new LinkedHashMap<>();
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private final Map<String, Invoice> invoices = new LinkedHashMap<>();

    private HotelRegistry() {}

    public static HotelRegistry getInstance() {
        if (instance == null) {
            synchronized (HotelRegistry.class) {
                if (instance == null) {
                    instance = new HotelRegistry();
                }
            }
        }
        return instance;
    }

    public Map<String, Room> getRooms() { return rooms; }
    public Map<String, Guest> getGuests() { return guests; }
    public Map<String, Staff> getStaffMembers() { return staffMembers; }
    public Map<String, Reservation> getReservations() { return reservations; }
    public Map<String, Invoice> getInvoices() { return invoices; }

    public String nextGuestId() {
        return "G" + String.format("%03d", guests.size() + 1);
    }

    public String nextStaffId() {
        return "S" + String.format("%03d", staffMembers.size() + 1);
    }

    public String nextReservationId() {
        return "RES" + String.format("%04d", reservations.size() + 1);
    }

    public String nextInvoiceId() {
        return "INV" + String.format("%04d", invoices.size() + 1);
    }
}
