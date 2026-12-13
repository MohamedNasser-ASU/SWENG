package PolicyManagement;

import ReservationManagement.Reservation;
import ReservationManagement.ReservationManager;
import ReservationManagement.ReservationStatus;
import exceptions.InvalidDetailsException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Holds the hotel's cancellation rules and decides whether a cancellation is allowed. */
public class CancellationPolicy {
    private PolicyRules rules = new PolicyRules(0, 0);
    private final ReservationManager reservationManager;

    public CancellationPolicy(ReservationManager reservationManager) {
        this.reservationManager = reservationManager;
    }

    /** UC-24. Invalid rules throw and the current policy is kept. */
    public boolean setRules(PolicyRules rules) {
        if (rules == null) throw new InvalidDetailsException("Policy rules are missing.");
        if (rules.getDeadlineDays() < 0 || rules.getDeadlineDays() > 365)
            throw new InvalidDetailsException("The deadline must be between 0 and 365 days.");
        if (rules.getFee() < 0)
            throw new InvalidDetailsException("The cancellation fee cannot be negative.");
        this.rules = rules;
        return true;
    }

    /** UC-13. */
    public CancellationResult checkCancellation(String ref) {
        Reservation reservation = reservationManager.findByRef(ref);
        if (reservation.getStatus() != ReservationStatus.BOOKED)
            return new CancellationResult(false, 0,
                    "Only a booked reservation can be cancelled. This one is " + reservation.getStatus() + ".");
        long daysBefore = ChronoUnit.DAYS.between(LocalDate.now(), reservation.getCheckIn());
        if (daysBefore <= 0)
            return new CancellationResult(false, 0,
                    "The stay starts today, so it can no longer be cancelled. Please contact the front desk.");
        if (daysBefore < rules.getDeadlineDays())
            return new CancellationResult(true, rules.getFee(),
                    "Cancelling less than " + rules.getDeadlineDays() + " day(s) before arrival costs a fee of "
                            + String.format("%.2f", rules.getFee()) + ".");
        return new CancellationResult(true, 0, "This reservation can be cancelled free of charge.");
    }

    public PolicyRules getRules() {
        return rules;
    }
}
