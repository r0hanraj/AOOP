import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        // 1. Run the shared Design-by-Contract test suite against all 3 valid implementations
        SpotAllocatorContractTest.runAll("FirstFitSpotAllocator", FirstFitSpotAllocator::new);
        SpotAllocatorContractTest.runAll("ZonePrioritySpotAllocator", ZonePrioritySpotAllocator::new);
        SpotAllocatorContractTest.runAll("LeastUsedSpotAllocator", LeastUsedSpotAllocator::new);

        // 2. Run the exact same suite against the Saboteur to prove violations are caught
        SpotAllocatorContractTest.runAll("SaboteurSpotAllocator (Expected Failures)", SaboteurSpotAllocator::new);

        // 3. Demonstrate differing valid allocation strategies under the same contract
        System.out.println("--- Strategy Comparison for EV Vehicle ---");
        Vehicle ev = new Vehicle("TS09EV2026", VehicleType.EV, false);
        SpotAllocator ff = new FirstFitSpotAllocator(SpotAllocatorContractTest.sampleLot());
        SpotAllocator zp = new ZonePrioritySpotAllocator(SpotAllocatorContractTest.sampleLot());
        Optional<AllocationTicket> t1 = ff.allocate(ev);
        Optional<AllocationTicket> t2 = zp.allocate(ev);
        System.out.println("FirstFit assigned    : " + t1.map(AllocationTicket::spotId).orElse("NONE"));
        System.out.println("ZonePriority assigned: " + t2.map(AllocationTicket::spotId).orElse("NONE"));
    }
}
