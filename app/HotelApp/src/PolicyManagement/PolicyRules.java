package PolicyManagement;

/**
 * The cancellation rule: cancelling at least deadlineDays before arrival is free;
 * cancelling later than that costs the fee. A stay cannot be cancelled on or after its arrival date.
 */
public class PolicyRules {
    private final int deadlineDays;
    private final double fee;

    public PolicyRules(int deadlineDays, double fee) {
        this.deadlineDays = deadlineDays;
        this.fee = fee;
    }

    public int getDeadlineDays() { return deadlineDays; }
    public double getFee() { return fee; }

    @Override
    public String toString() {
        return "Free cancellation up to " + deadlineDays + " day(s) before arrival; after that a fee of "
                + String.format("%.2f", fee) + " applies.";
    }
}
