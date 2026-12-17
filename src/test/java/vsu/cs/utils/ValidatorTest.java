package vsu.cs.utils;

import org.junit.jupiter.api.Test;
import vsu.cs.domain.AppointmentStatus;
import vsu.cs.exception.InvalidStateException;
import vsu.cs.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorTest {

    @Test
    void requireNotBlank_throwsOnNull() {
        assertThrows(ValidationException.class, () -> Validator.requireNotBlank(null, "Name"));
    }

    @Test
    void requireNotBlank_throwsOnBlank() {
        assertThrows(ValidationException.class, () -> Validator.requireNotBlank("   ", "Name"));
    }

    @Test
    void requireNotBlank_ok() {
        assertDoesNotThrow(() -> Validator.requireNotBlank("Иван", "Name"));
    }

    @Test
    void requirePositive_double_throwsOnNegative() {
        assertThrows(ValidationException.class, () -> Validator.requirePositive(-1.0, "Price"));
    }

    @Test
    void requirePositive_double_okOnZero() {
        assertDoesNotThrow(() -> Validator.requirePositive(0.0, "Price"));
    }

    @Test
    void requirePositive_int_throwsOnZero() {
        assertThrows(ValidationException.class, () -> Validator.requirePositive(0, "Quantity"));
    }

    @Test
    void requireExperienceInRange_throwsOnNegative() {
        assertThrows(ValidationException.class, () -> Validator.requireExperienceInRange(-1, "Experience"));
    }

    @Test
    void requireExperienceInRange_throwsOnTooLarge() {
        assertThrows(ValidationException.class, () -> Validator.requireExperienceInRange(61, "Experience"));
    }

    @Test
    void requireExperienceInRange_ok() {
        assertDoesNotThrow(() -> Validator.requireExperienceInRange(10, "Experience"));
    }

    @Test
    void requireAllowedTransition_allowsPlannedToInProgress() {
        assertDoesNotThrow(() -> Validator.requireAllowedTransitionChangeStatus(
                AppointmentStatus.PLANNED, AppointmentStatus.IN_PROGRESS));
    }

    @Test
    void requireAllowedTransition_forbidsPlannedToDone() {
        assertThrows(InvalidStateException.class, () -> Validator.requireAllowedTransitionChangeStatus(
                AppointmentStatus.PLANNED, AppointmentStatus.DONE));
    }

    @Test
    void requireAllowedTransition_forbidsFromDone() {
        assertThrows(InvalidStateException.class, () -> Validator.requireAllowedTransitionChangeStatus(
                AppointmentStatus.DONE, AppointmentStatus.IN_PROGRESS));
    }
}
