import congruenT.VerificationResult;
import sContracts.ExchangeEnergyContract;
import testSC.TestExchangeEnergySC;

class PublishedDiagnosticChecks extends TestExchangeEnergySC {
    public static void main(String[] args) {
        String[][] expected = {
            {null, "SourceDiffersFromTarget", "QuantityGreaterThanZero", "SourceSurplusGreaterEqualQuantity"},
            {null, "SourceDiffersFromTarget", "QuantityGreaterThanZero", "SourceSurplusGreaterEqualQuantity", "TargetEqualsGrid"},
            {null, "SourceAndTargetCommunitiesDiffer", "SourceDiffersFromTarget", "QuantityGreaterThanZero",
                "SourceSurplusGreaterEqualQuantity", "TargetNeedGreaterEqualQuantity"}
        };
        var fixtures = new PublishedDiagnosticChecks().transactions;
        var contract = new ExchangeEnergyContract();
        int accepted = 0;
        int rejected = 0;
        for (int type = 0; type < expected.length; type++) {
            if (fixtures.get(type).size() != expected[type].length) {
                throw new AssertionError("Fixture count");
            }
            for (int index = 0; index < expected[type].length; index++) {
                String rule = expected[type][index];
                var tx = fixtures.get(type).get(index);
                var want = rule == null
                    ? new VerificationResult(VerificationResult.Outcome.ACCEPTED, null)
                    : new VerificationResult(VerificationResult.Outcome.RULE_FAILED, "vRules." + rule);
                var actual = contract.verify(tx);
                if (!actual.equals(want)) {
                    throw new AssertionError(want + " != " + actual);
                }
                if (actual.accepted()) {
                    accepted++;
                } else {
                    rejected++;
                }
                System.out.printf("%s/%d: %s%n", tx.getClass().getSimpleName(), index + 1, actual);
            }
        }
        if (accepted != 3 || rejected != 12) {
            throw new AssertionError("Decision counts");
        }
        System.out.printf("Structured outcomes: %d accepted and %d matching failure identifiers%n", accepted, rejected);
    }
}
