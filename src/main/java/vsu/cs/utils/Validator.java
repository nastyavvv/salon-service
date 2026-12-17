package vsu.cs.utils;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.exception.InvalidStateException;
import vsu.cs.exception.ValidationException;

import static vsu.cs.domain.Constraints.MAX_EXPERIENCE_YEARS;

public final class Validator {

    private Validator() {}

    public static void requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " must not be blank");
        }
    }

    public static void requirePositive(double value, String fieldName) {
        if (value < 0) {
            throw new ValidationException(fieldName + " must be >= 0");
        }
    }

    public static void requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be > 0");
        }
    }

    public static void requireExperienceInRange(int years, String fieldName) {
        if (years < 0 || years > MAX_EXPERIENCE_YEARS) {
            throw new ValidationException("Invalid " + fieldName + ": " + years
                    + " (must be 0.." + MAX_EXPERIENCE_YEARS + ")");
        }
    }

    public static void requireAllowedTransitionChangeStatus(AppointmentStatus from, AppointmentStatus to) {
        boolean allowed = switch (from) {
            case PLANNED -> to == AppointmentStatus.IN_PROGRESS || to == AppointmentStatus.CANCELLED;
            case IN_PROGRESS -> to == AppointmentStatus.DONE || to == AppointmentStatus.CANCELLED;
            case DONE, CANCELLED -> false;
        };

        if (!allowed) {
            throw new InvalidStateException("Illegal status transition: " + from + " -> " + to);
        }
    }

    public static void requireAppointmentEditable(Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.DONE
                || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidStateException("Cannot modify appointment in status " + appointment.getStatus());
        }
    }
}
