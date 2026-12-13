package BillingManagement;

import ReservationManagement.Reservation;
import ReservationManagement.ReservationStatus;

import java.util.ArrayList;
import java.util.List;

/** The bill for one reservation: room charges, extras, fees, payments and the balance due. */
public class Bill {
    private final String billId;
    private final Reservation reservation;
    private double charges;
    private double extras;
    private double fees;
    private double total;
    private final ArrayList<Double> payments = new ArrayList<>();
    private double balance;

    public Bill(String billId, Reservation reservation) {
        this.billId = billId;
        this.reservation = reservation;
        refresh();
    }

    /**
     * Recalculates the charges from the reservation. A cancelled booking is billed only its fee.
     * Payments already recorded are kept.
     */
    public void refresh() {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            charges = 0;
            extras = 0;
        } else {
            charges = reservation.getRoomCharges();
            extras = reservation.getExtrasTotal();
        }
        fees = reservation.getFee();
        total = round(charges + extras + fees);
        balance = Math.max(0, round(total - getPaid()));
    }

    /** Records a payment inside the app. No money is transferred. BillManager checks the amount first. */
    void addPayment(double amount) {
        payments.add(round(amount));
        balance = Math.max(0, round(total - getPaid()));
    }

    public double getPaid() {
        double sum = 0;
        for (double payment : payments) sum += payment;
        return round(sum);
    }

    public boolean isSettled() {
        return balance <= 0;
    }

    public String getBillId() { return billId; }
    public Reservation getReservation() { return reservation; }
    public double getCharges() { return charges; }
    public double getExtras() { return extras; }
    public double getFees() { return fees; }
    public double getTotal() { return total; }
    public List<Double> getPayments() { return new ArrayList<>(payments); }
    public double getBalance() { return balance; }

    static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    @Override
    public String toString() {
        return billId + " | " + reservation.getRef() + " | " + reservation.getGuest().getFullName()
                + " | Total " + String.format("%.2f", total) + " | Paid " + String.format("%.2f", getPaid())
                + " | Balance " + String.format("%.2f", balance);
    }
}
