import java.util.Objects;

/**
 * Domain entity representing an active logistics delivery.
 * Demonstrates the Law of Demeter ("Tell, Don't Ask"):
 * Instead of callers writing:
 *   delivery.getRoute().getCurrentLeg().getDestination().getCoordinates().distanceKmTo(pos)
 * Callers simply invoke:
 *   delivery.remainingDistanceToNextStopKm(pos)
 */
public final class Delivery {
    private final String deliveryId;
    private final String recipientContact;
    private final Route route;

    public Delivery(String deliveryId, String recipientContact, Route route) {
        if (deliveryId == null || deliveryId.isBlank()) {
            throw new IllegalArgumentException("deliveryId must not be blank.");
        }
        if (recipientContact == null || recipientContact.isBlank()) {
            throw new IllegalArgumentException("recipientContact must not be blank.");
        }
        this.deliveryId = deliveryId;
        this.recipientContact = recipientContact;
        this.route = Objects.requireNonNull(route, "route must not be null.");
    }

    public String deliveryId() { return deliveryId; }
    public String recipientContact() { return recipientContact; }

    /** Law-of-Demeter compliant query: delegates cleanly to immediate collaborator (Route). */
    public String nextStopName() {
        return route.currentDestinationName();
    }

    /** Law-of-Demeter compliant query: no getter train-wreck exposed to callers. */
    public double remainingDistanceToNextStopKm(Coordinates vehiclePosition) {
        return route.remainingDistanceOnCurrentLegKm(vehiclePosition);
    }

    public double plannedTotalDistanceKm() {
        return route.totalDistanceKm();
    }

    public boolean arriveAtCurrentStop() {
        return route.advanceToNextLeg();
    }
}
