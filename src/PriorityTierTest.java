
public class PriorityTierTest {

    public static void main(String[] args) {

        PriorityTier tier = new PriorityTier(4);

        Process p1 = new Process("P1", 0, 5, 4);
        Process p2 = new Process("P2", 1, 6, 2);
        Process p3 = new Process("P3", 2, 4, 3);

        tier.add(p1, 3);
        tier.add(p2, 7);
        tier.add(p3, 11);

        System.out.println("Snapshot at time 11:");
        System.out.println(tier.snapshot(11));

        Process selected = tier.pickNext(11);
        System.out.println("Selected: " + selected.name);

        System.out.println();

        System.out.println("Snapshot at time 15:");
        System.out.println(tier.snapshot(15));

        selected = tier.pickNext(15);
        System.out.println("Selected: " + selected.name);
    }
}
