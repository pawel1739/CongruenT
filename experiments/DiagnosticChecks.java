import congruenT.AbstractConfigSC;
import congruenT.AbstractTransaction;
import congruenT.VerificationResult;
import congruenT.VerificationRule;
import java.util.ArrayList;
import java.util.List;
import sContracts.ExchangeEnergyContract;
import sContracts.TransactionGrid;
import sContracts.TransactionIn;
import vRules.QuantityGreaterThanZero;
import vRules.TargetEqualsGrid;

class DiagnosticChecks {
    private static final class GridContract extends AbstractConfigSC {
        GridContract(VerificationRule... rules) {
            super(new Configuration(TransactionGrid.class, List.of(rules)));
        }
    }

    private record TracedRule(VerificationRule delegate, List<String> calls) implements VerificationRule {
        @Override
        public boolean runRule(AbstractTransaction transaction) {
            calls.add(ruleId());
            return delegate.runRule(transaction);
        }

        @Override
        public String ruleId() {
            return delegate.ruleId();
        }
    }

    public static void main(String[] args) {
        var calls = new ArrayList<String>();
        var quantity = new TracedRule(new QuantityGreaterThanZero(), calls);
        var target = new TracedRule(new TargetEqualsGrid(), calls);
        AbstractTransaction invalidGrid = new TransactionGrid(0, 1000, 2500, 0, 10, 100, 2000, 3000);

        checkOrder(invalidGrid, quantity, target, calls);
        checkOrder(invalidGrid, target, quantity, calls);

        calls.clear();
        var gridOnly = new GridContract(quantity, target);
        require(gridOnly.verify(null).equals(
                new VerificationResult(VerificationResult.Outcome.NULL_TRANSACTION, null)), "Null input");
        require(gridOnly.verify(new TransactionIn(500, 1000, 2500, 0, 10, 100, 200)).equals(
                new VerificationResult(VerificationResult.Outcome.UNREGISTERED_TRANSACTION_TYPE, null)),
                "Unregistered transaction");
        require(calls.isEmpty(), "Rejected inputs must not execute rules");

        var validGrid = new TransactionGrid(500, 1000, 2500, 0, 10, 100, 2000, 2000);
        require(gridOnly.verify(validGrid).equals(
                new VerificationResult(VerificationResult.Outcome.ACCEPTED, null)), "Accepted transaction");
        require(calls.equals(List.of(quantity.ruleId(), target.ruleId())), "Success runs rules in order");
        require(new ExchangeEnergyContract().checkSC(validGrid), "Existing overload accepts a valid transaction");
        require(!new ExchangeEnergyContract().checkSC((TransactionGrid) invalidGrid),
                "Existing overload rejects the invalid transaction");
        require(new AbstractConfigSC() {}.verify(validGrid).outcome() ==
                VerificationResult.Outcome.NO_RULES_CONFIGURED, "Empty legacy configuration");

        calls.clear();
        var distinct = new TracedRule(new vRules.SourceDiffersFromTarget(), calls);
        var middleFailure = new GridContract(distinct, quantity, target);
        require(middleFailure.verify(invalidGrid).equals(
                new VerificationResult(VerificationResult.Outcome.RULE_FAILED, quantity.ruleId())),
                "Report failure in the middle of the list");
        require(calls.equals(List.of(distinct.ruleId(), quantity.ruleId())),
                "Run the successful prefix and the failing rule only");

        var customRejection = new VerificationRule() {
            @Override
            public boolean runRule(AbstractTransaction transaction) {
                return false;
            }

            @Override
            public String ruleId() {
                calls.add("ruleId");
                return null;
            }
        };
        var customContract = new GridContract(customRejection);
        calls.clear();
        require(!customContract.checkSC(invalidGrid) && calls.isEmpty(),
                "Boolean verification never consults diagnostic metadata");
        require(customContract.verify(invalidGrid).equals(new VerificationResult(
                VerificationResult.Outcome.RULE_FAILED, customRejection.getClass().getName())),
                "Missing diagnostic identifier falls back to the rule class");
        require(calls.equals(List.of("ruleId")), "Structured verification consults the identifier once");

        System.out.println("Diagnostic checks: PASS");
    }

    private static void checkOrder(AbstractTransaction transaction, VerificationRule first,
            VerificationRule second, List<String> calls) {
        calls.clear();
        var contract = new GridContract(first, second);
        VerificationResult result = contract.verify(transaction);
        require(result.equals(new VerificationResult(VerificationResult.Outcome.RULE_FAILED, first.ruleId())),
                "The first failed rule must be reported");
        require(calls.equals(List.of(first.ruleId())), "The second rule must not run");
        System.out.println("Rejected by " + result.failedRuleId() + " with " + calls.size() + " rule call");
    }

    private static void require(boolean passed, String scenario) {
        if (!passed) {
            throw new AssertionError(scenario);
        }
    }
}
