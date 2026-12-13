package PolicyManagement;

/** Whether a reservation may be cancelled, the fee that applies, and the reason to show the guest. */
public class CancellationResult {
    private final boolean allowed;
    private final double fee;
    private final String reason;

    public CancellationResult(boolean allowed, double fee, String reason) {
        this.allowed = allowed;
        this.fee = fee;
        this.reason = reason;
    }

    public boolean isAllowed() { return allowed; }
    public double getFee() { return fee; }
    public String getReason() { return reason; }

    @Override
    public String toString() {
        return reason;
    }
}
