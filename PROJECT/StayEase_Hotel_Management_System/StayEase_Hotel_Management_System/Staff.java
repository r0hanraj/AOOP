/**
 * Encapsulated Staff entity managed by the Administrator role.
 */
public class Staff {
    private final String staffId;
    private final String name;
    private final String role;
    private final String shift;

    public Staff(String staffId, String name, String role, String shift) {
        if (staffId == null || staffId.isBlank()) {
            throw new StayEaseException("Staff ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new StayEaseException("Staff name must not be blank.");
        }
        if (role == null || role.isBlank()) {
            throw new StayEaseException("Staff role must not be blank.");
        }
        if (shift == null || shift.isBlank()) {
            throw new StayEaseException("Staff shift must not be blank.");
        }
        this.staffId = staffId.trim().toUpperCase();
        this.name = name.trim();
        this.role = role.trim();
        this.shift = shift.trim();
    }

    public String getStaffId() { return staffId; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getShift() { return shift; }

    @Override
    public String toString() {
        return String.format("%-6s | %-18s | %-15s | Shift: %s", staffId, name, role, shift);
    }
}
