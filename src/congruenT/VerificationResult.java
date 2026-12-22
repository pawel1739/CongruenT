package congruenT;

import java.util.Objects;

/**
 * Outcome of one verification. A rule identifier is present only for RULE_FAILED.
 */
public record VerificationResult(Outcome outcome, String failedRuleId) {
    public enum Outcome {
        ACCEPTED,
        RULE_FAILED,
        UNREGISTERED_TRANSACTION_TYPE,
        NULL_TRANSACTION,
        NO_RULES_CONFIGURED
    }

    public VerificationResult {
        Objects.requireNonNull(outcome, "outcome");
        if ((outcome == Outcome.RULE_FAILED) != (failedRuleId != null)) {
            throw new IllegalArgumentException("Only a rule failure carries a rule identifier");
        }
    }

    public boolean accepted() {
        return outcome == Outcome.ACCEPTED;
    }
}
