import java.time.LocalDate;
import java.util.*;

/**
 * Core Application Service coordinating all 6 StayEase modules:
 *   1. Room Management
 *   2. Guest Registration
 *   3. Reservations (with overlap prevention)
 *   4. Stay Management (Check-in / Check-out)
 *   5. Billing & Invoices
 *   6. Operational Reports
 */
public class HotelService {
    private final HotelRegistry registry;
    private final FileStorageService storage;

    public HotelService(HotelRegistry registry, FileStorageService storage) {
        this.registry = Objects.requireNonNull(registry, "registry required");
        this.storage = Objects.requireNonNull(storage, "storage required");
        this.storage.loadAll(registry);
        seedDefaultDataIfEmpty();
    }

    private void seedDefaultDataIfEmpty() {
        if (registry.getRooms().isEmpty()) {
            addRoom(RoomType.STANDARD, "101", 2500.00);
            addRoom(RoomType.STANDARD, "102", 2500.00);
            addRoom(RoomType.DELUXE, "201", 4200.00);
            addRoom(RoomType.DELUXE, "202", 4500.00);
            addRoom(RoomType.SUITE, "301", 8500.00);
        }
        if (registry.getStaffMembers().isEmpty()) {
            addStaff("Ananya Rao", "Front Desk", "Morning");
            addStaff("Vikram Nair", "Housekeeping", "Day");
            addStaff("Meera Iyer", "Duty Manager", "Night");
        }
    }

    // ---------- MODULE 1: ROOM MANAGEMENT (ADMIN) ----------

    public Room addRoom(RoomType type, String roomNumber, double baseRatePerNight) {
        String key = roomNumber == null ? "" : roomNumber.trim().toUpperCase();
        if (registry.getRooms().containsKey(key)) {
            throw new StayEaseException("Room " + key + " already exists.");
        }
        Room room = RoomFactory.createRoom(type, key, baseRatePerNight, false);
        registry.getRooms().put(room.getRoomNumber(), room);
        storage.saveAll(registry);
        return room;
    }

    public void updateRoomRate(String roomNumber, double newRate) {
        Room room = requireRoom(roomNumber);
        room.setBaseRatePerNight(newRate);
        storage.saveAll(registry);
    }

    public void setRoomMaintenance(String roomNumber, boolean underMaintenance) {
        Room room = requireRoom(roomNumber);
        room.setUnderMaintenance(underMaintenance);
        storage.saveAll(registry);
    }

    public Collection<Room> getAllRooms() {
        return Collections.unmodifiableCollection(registry.getRooms().values());
    }

    // ---------- STAFF MANAGEMENT (ADMIN) ----------

    public Staff addStaff(String name, String role, String shift) {
        Staff staff = new Staff(registry.nextStaffId(), name, role, shift);
        registry.getStaffMembers().put(staff.getStaffId(), staff);
        storage.saveAll(registry);
        return staff;
    }

    public Collection<Staff> getAllStaff() {
        return Collections.unmodifiableCollection(registry.getStaffMembers().values());
    }

    // ---------- MODULE 2: GUEST REGISTRATION ----------

    public Guest registerGuest(String fullName, String phone, String email) {
        Guest guest = new Guest(registry.nextGuestId(), fullName, phone, email);
        registry.getGuests().put(guest.getGuestId(), guest);
        storage.saveAll(registry);
        return guest;
    }

    public Collection<Guest> getAllGuests() {
        return Collections.unmodifiableCollection(registry.getGuests().values());
    }

    // ---------- MODULE 3: AVAILABILITY SEARCH & RESERVATIONS ----------

    public boolean isRoomAvailable(String roomNumber, DateRange requestedRange) {
        Room room = requireRoom(roomNumber);
        if (room.isUnderMaintenance()) {
            return false;
        }
        for (Reservation existing : registry.getReservations().values()) {
            if (existing.getRoomNumber().equals(room.getRoomNumber())
                    && existing.occupiesRoom()
                    && existing.getStayPeriod().overlapsWith(requestedRange)) {
                return false;
            }
        }
        return true;
    }

    public List<Room> searchAvailableRooms(DateRange requestedRange, RoomType optionalFilter) {
        List<Room> available = new ArrayList<>();
        for (Room room : registry.getRooms().values()) {
            if (optionalFilter != null && room.getRoomType() != optionalFilter) {
                continue;
            }
            if (isRoomAvailable(room.getRoomNumber(), requestedRange)) {
                available.add(room);
            }
        }
        return available;
    }

    public Reservation createReservation(String guestId, String roomNumber, DateRange stayPeriod) {
        Guest guest = requireGuest(guestId);
        Room room = requireRoom(roomNumber);
        if (!isRoomAvailable(room.getRoomNumber(), stayPeriod)) {
            throw new RoomNotAvailableException(
                    "Room " + room.getRoomNumber() + " is not available for " + stayPeriod + ".");
        }
        Reservation reservation = new Reservation(
                registry.nextReservationId(),
                guest.getGuestId(),
                room.getRoomNumber(),
                stayPeriod,
                ReservationStatus.CONFIRMED
        );
        registry.getReservations().put(reservation.getReservationId(), reservation);
        storage.saveAll(registry);
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = requireReservation(reservationId);
        reservation.cancel();
        storage.saveAll(registry);
    }

    public Collection<Reservation> getAllReservations() {
        return Collections.unmodifiableCollection(registry.getReservations().values());
    }

    // ---------- MODULE 4 & 5: CHECK-IN, CHECK-OUT & BILLING ----------

    public void checkIn(String reservationId) {
        Reservation reservation = requireReservation(reservationId);
        reservation.checkIn();
        storage.saveAll(registry);
    }

    public Invoice checkOutAndGenerateInvoice(
            String reservationId,
            double extraServiceCharges,
            String paymentMode
    ) {
        Reservation reservation = requireReservation(reservationId);
        Room room = requireRoom(reservation.getRoomNumber());
        Guest guest = requireGuest(reservation.getGuestId());
        PaymentMethod paymentMethod = PaymentFactory.createPayment(paymentMode);

        // Transition status: CHECKED_IN -> CHECKED_OUT
        reservation.checkOut();

        // Polymorphic tariff calculation based on Room subclass (Standard / Deluxe / Suite)
        int nights = reservation.getStayPeriod().getNights();
        double tariff = room.calculateTariff(nights);

        Invoice invoice = new Invoice(
                registry.nextInvoiceId(),
                reservation.getReservationId(),
                guest.getGuestId(),
                room.getRoomNumber(),
                nights,
                tariff,
                extraServiceCharges,
                paymentMethod.getMethodName(),
                LocalDate.now()
        );

        String paymentConfirmation = paymentMethod.processPayment(invoice.getInvoiceId(), invoice.getGrandTotal());
        registry.getInvoices().put(invoice.getInvoiceId(), invoice);
        storage.saveAll(registry);

        System.out.println("  [PAYMENT] " + paymentConfirmation);
        System.out.println(invoice.formatReceipt(guest.getFullName(), room.getRoomType()));
        return invoice;
    }

    public Collection<Invoice> getAllInvoices() {
        return Collections.unmodifiableCollection(registry.getInvoices().values());
    }

    // ---------- MODULE 6: OPERATIONAL REPORTS (ADMIN) ----------

    public String generateOperationalReport() {
        long totalRooms = registry.getRooms().size();
        long maintenanceRooms = registry.getRooms().values().stream().filter(Room::isUnderMaintenance).count();
        long confirmed = registry.getReservations().values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED).count();
        long checkedIn = registry.getReservations().values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.CHECKED_IN).count();
        long checkedOut = registry.getReservations().values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.CHECKED_OUT).count();
        long cancelled = registry.getReservations().values().stream()
                .filter(r -> r.getStatus() == ReservationStatus.CANCELLED).count();
        double totalRevenue = registry.getInvoices().values().stream()
                .mapToDouble(Invoice::getGrandTotal).sum();

        StringBuilder sb = new StringBuilder();
        sb.append("====================================================
");
        sb.append("        STAYEASE OPERATIONAL SUMMARY REPORT
");
        sb.append("====================================================
");
        sb.append(String.format("Total Rooms Registered  : %d (Maintenance: %d)
", totalRooms, maintenanceRooms));
        sb.append(String.format("Total Guests Registered : %d
", registry.getGuests().size()));
        sb.append(String.format("Total Staff Registered  : %d
", registry.getStaffMembers().size()));
        sb.append("----------------------------------------------------
");
        sb.append(String.format("Reservations Confirmed  : %d
", confirmed));
        sb.append(String.format("Currently Checked-In    : %d
", checkedIn));
        sb.append(String.format("Completed Check-Outs    : %d
", checkedOut));
        sb.append(String.format("Cancelled Reservations  : %d
", cancelled));
        sb.append("----------------------------------------------------
");
        sb.append(String.format("Total Invoices Issued   : %d
", registry.getInvoices().size()));
        sb.append(String.format("Total Revenue Collected : INR %.2f
", totalRevenue));
        sb.append("====================================================
");
        return sb.toString();
    }

    // ---------- HELPERS ----------

    public Room requireRoom(String roomNumber) {
        String key = roomNumber == null ? "" : roomNumber.trim().toUpperCase();
        Room room = registry.getRooms().get(key);
        if (room == null) {
            throw new EntityNotFoundException("Room not found: " + roomNumber);
        }
        return room;
    }

    public Guest requireGuest(String guestId) {
        String key = guestId == null ? "" : guestId.trim().toUpperCase();
        Guest guest = registry.getGuests().get(key);
        if (guest == null) {
            throw new EntityNotFoundException("Guest not found: " + guestId);
        }
        return guest;
    }

    public Reservation requireReservation(String reservationId) {
        String key = reservationId == null ? "" : reservationId.trim().toUpperCase();
        Reservation res = registry.getReservations().get(key);
        if (res == null) {
            throw new EntityNotFoundException("Reservation not found: " + reservationId);
        }
        return res;
    }
}
