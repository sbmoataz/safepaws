package tn.epi.safepaws.adoption;

/** Machine à états stricte du parcours d'adoption. */
public enum ApplicationStatus {
    SUBMITTED, UNDER_REVIEW, HOME_CHECK, APPROVED, REJECTED, COMPLETED;

    public boolean canMoveTo(ApplicationStatus next) {
        return switch (this) {
            case SUBMITTED -> next == UNDER_REVIEW;
            case UNDER_REVIEW -> next == HOME_CHECK || next == REJECTED;
            case HOME_CHECK -> next == APPROVED || next == REJECTED;
            case APPROVED -> next == COMPLETED || next == REJECTED;
            case REJECTED, COMPLETED -> false;
        };
    }
}
