package tn.epi.safepaws.adoption;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ApplicationStatusTest {
    @Test
    void forbidsSkippingSteps() {
        assertTrue(ApplicationStatus.SUBMITTED.canMoveTo(ApplicationStatus.UNDER_REVIEW));
        assertFalse(ApplicationStatus.SUBMITTED.canMoveTo(ApplicationStatus.APPROVED));
        assertFalse(ApplicationStatus.COMPLETED.canMoveTo(ApplicationStatus.REJECTED));
    }
}
