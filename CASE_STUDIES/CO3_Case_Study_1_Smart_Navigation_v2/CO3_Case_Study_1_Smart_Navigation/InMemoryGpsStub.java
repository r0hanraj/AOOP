/**
 * Pure in-memory GPS stub (zero hardware/network dependencies) for fast domain testing.
 */
public class InMemoryGpsStub implements GpsPort {
    private Coordinates fixedPosition;

    public InMemoryGpsStub(Coordinates fixedPosition) {
        this.fixedPosition = fixedPosition;
    }

    public void moveTo(Coordinates nextPosition) {
        this.fixedPosition = nextPosition;
    }

    @Override
    public Coordinates currentPosition(String vehicleId) {
        return fixedPosition;
    }
}
