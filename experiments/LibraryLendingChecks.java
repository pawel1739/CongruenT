import congruenT.AbstractConfigSC;
import congruenT.AbstractTransaction;
import congruenT.VerificationResult;
import congruenT.VerificationRule;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

class LibraryLendingChecks {
    private static final String AVAILABILITY = "COPY_AVAILABLE";
    private static final String LIMIT = "BORROWER_WITHIN_LIMIT";

    private static final class LoanRequest extends AbstractTransaction {
        private final boolean copyAvailable;
        private final int activeLoans;
        private final int loanLimit;

        LoanRequest(boolean copyAvailable, int activeLoans, int loanLimit) {
            this.copyAvailable = copyAvailable;
            this.activeLoans = activeLoans;
            this.loanLimit = loanLimit;
        }
    }

    private record TracedLoanRule(String ruleId, Predicate<LoanRequest> condition,
                                  List<String> calls) implements VerificationRule {
        @Override
        public boolean runRule(AbstractTransaction transaction) {
            calls.add(ruleId);
            return condition.test((LoanRequest) transaction);
        }
    }

    private static final class LendingContract extends AbstractConfigSC {
        LendingContract(VerificationRule first, VerificationRule second) {
            super(new Configuration(LoanRequest.class, List.of(first, second)));
        }
    }

    public static void main(String[] args) {
        var calls = new ArrayList<String>();
        var availability = new TracedLoanRule(AVAILABILITY, request -> request.copyAvailable, calls);
        var limit = new TracedLoanRule(LIMIT, request -> request.activeLoans < request.loanLimit, calls);
        var availabilityFirst = new LendingContract(availability, limit);
        var limitFirst = new LendingContract(limit, availability);
        var bothFail = new LoanRequest(false, 5, 5);

        check(1, availabilityFirst, new LoanRequest(true, 4, 5), null,
                List.of(AVAILABILITY, LIMIT), calls);
        check(2, availabilityFirst, new LoanRequest(false, 4, 5), AVAILABILITY,
                List.of(AVAILABILITY), calls);
        check(3, availabilityFirst, new LoanRequest(true, 5, 5), LIMIT,
                List.of(AVAILABILITY, LIMIT), calls);
        check(4, availabilityFirst, bothFail, AVAILABILITY, List.of(AVAILABILITY), calls);
        check(5, limitFirst, bothFail, LIMIT, List.of(LIMIT), calls);

        System.out.println("Library lending checks: 5/5 PASS");
    }

    private static void check(int run, LendingContract contract, LoanRequest request,
                              String failedRuleId, List<String> expectedCalls, List<String> calls) {
        var expectedOutcome = failedRuleId == null
                ? VerificationResult.Outcome.ACCEPTED : VerificationResult.Outcome.RULE_FAILED;
        var expected = new VerificationResult(expectedOutcome, failedRuleId);

        calls.clear();
        VerificationResult actual = contract.verify(request);
        require(run, expected.equals(actual), "Expected " + expected + ", got " + actual);
        require(run, expectedCalls.equals(calls), "verify() trace: " + calls);
        List<String> diagnosticTrace = List.copyOf(calls);

        calls.clear();
        boolean accepted = contract.checkSC(request);
        require(run, accepted == actual.accepted(), "Boolean and structured decisions differ");
        require(run, expectedCalls.equals(calls), "checkSC() trace: " + calls);
        System.out.printf("Library lending %d: %s, failedRuleId=%s, verify=%s, checkSC=%b, Boolean trace=%s%n",
                run, actual.outcome(), actual.failedRuleId(), diagnosticTrace, accepted, calls);
    }

    private static void require(int run, boolean condition, String details) {
        if (!condition) {
            throw new AssertionError("Library lending run " + run + ": " + details);
        }
    }
}
