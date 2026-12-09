import congruenT.AbstractConfigSC;
import congruenT.AbstractTransaction;
import congruenT.VerificationRule;
import java.util.ArrayList;
import java.util.List;
import sContracts.ExchangeEnergyContract;
import sContracts.TransactionGrid;
import sContracts.TransactionIn;
import vRules.QuantityGreaterThanZero;

class RegistryChecks {
    private static final class QuantityOnlyContract extends AbstractConfigSC {
        QuantityOnlyContract(List<VerificationRule> rules) {
            super(new Configuration(TransactionIn.class, rules));
        }
    }

    public static void main(String[] args) {
        AbstractTransaction wrongGrid = new TransactionGrid(500, 1000, 2500, 0, 10, 100, 2000, 3000);
        require(!new ExchangeEnergyContract().checkSC(wrongGrid), "Grid dispatch through abstract type");

        // Both contracts use the existing QuantityGreaterThanZero implementation.
        var rules = new ArrayList<VerificationRule>();
        rules.add(new QuantityGreaterThanZero());
        var contract = new QuantityOnlyContract(rules);
        rules.clear();
        require(contract.checkSC(new TransactionIn(500, 1000, 2500, 0, 10, 100, 200)),
                "Shared rule, positive quantity and configuration snapshot");
        require(!contract.checkSC(new TransactionIn(0, 1000, 2500, 0, 10, 100, 200)),
                "Shared rule, zero quantity");
        require(!contract.checkSC(wrongGrid), "Unregistered transaction type");
        require(!contract.checkSC(null), "Null transaction");
        System.out.println("Registry checks: 5/5 PASS");
    }

    private static void require(boolean condition, String scenario) {
        if (!condition) {
            throw new AssertionError(scenario);
        }
    }
}
