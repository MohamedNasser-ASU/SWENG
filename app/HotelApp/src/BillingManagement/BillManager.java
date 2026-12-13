package BillingManagement;

import ReservationManagement.Reservation;
import ReservationManagement.ReservationManager;
import exceptions.InvalidPaymentException;
import exceptions.RecordNotFoundException;

import java.util.ArrayList;
import java.util.List;

/** Holds every bill and records payments. */
public class BillManager {
    private final ArrayList<Bill> bills = new ArrayList<>();
    private final ReservationManager reservationManager;

    public BillManager(ReservationManager reservationManager) {
        this.reservationManager = reservationManager;
    }

    /** UC-19. Creates the reservation's bill the first time, or recalculates it after that. */
    public Bill prepareFinalBill(String ref) {
        Reservation reservation = reservationManager.findByRef(ref);
        Bill bill = reservation.getBill();
        if (bill == null) {
            bill = new Bill(String.format("B%03d", bills.size() + 1), reservation);
            bills.add(bill);
            reservation.setBill(bill);
        } else {
            bill.refresh();
        }
        return bill;
    }

    /** UC-20. True when the bill has a balance and the amount is positive and not more than it. */
    public boolean isBalanceDue(String ref, double amount) {
        Bill bill = billFor(ref);
        return bill.getBalance() > 0 && amount > 0 && Bill.round(amount) <= bill.getBalance();
    }

    /** UC-20. Refuses a payment once the balance is zero, so a payment can never be recorded twice. */
    public Bill recordPayment(String ref, double amount) {
        Bill bill = billFor(ref);
        if (bill.isSettled())
            throw new InvalidPaymentException("This bill is already settled. No payment is needed.");
        if (amount <= 0)
            throw new InvalidPaymentException("Payment amount must be greater than zero.");
        if (!isBalanceDue(ref, amount))
            throw new InvalidPaymentException("The payment of " + String.format("%.2f", amount)
                    + " is more than the balance due (" + String.format("%.2f", bill.getBalance()) + ").");
        bill.addPayment(amount);
        return bill;
    }

    /** UC-19. */
    public double getBalance(String ref) {
        return billFor(ref).getBalance();
    }

    /** UC-27. */
    public List<Bill> getAllBills() {
        return new ArrayList<>(bills);
    }

    /** UC-05 / UC-27. */
    public Bill getBill(String billId) {
        if (billId != null) {
            for (Bill bill : bills) {
                if (bill.getBillId().equalsIgnoreCase(billId.trim())) return bill;
            }
        }
        throw new RecordNotFoundException("No bill found with id '" + billId + "'.");
    }

    private Bill billFor(String ref) {
        Reservation reservation = reservationManager.findByRef(ref);
        if (reservation.getBill() == null)
            throw new RecordNotFoundException("No bill has been prepared for reservation " + reservation.getRef()
                    + " yet. Start checkout first.");
        reservation.getBill().refresh();
        return reservation.getBill();
    }
}
