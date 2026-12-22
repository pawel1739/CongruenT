package congruenT;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
/************************************
 *  Author: Tomasz Górski
 *  e-mail: tomasz.gorski@ieee.org
 ************************************/
public abstract class AbstractConfigSC {
    protected List<VerificationRule> rulesList = new ArrayList<>();
    protected List<List<VerificationRule>> configurations = new ArrayList<>();
    private final Map<Class<? extends AbstractTransaction>, List<VerificationRule>> registeredConfigurations;

    public AbstractConfigSC() {
        configurations.add(new ArrayList<>());
        registeredConfigurations = null;
    }

    protected AbstractConfigSC(Configuration... configurations) {
        Map<Class<? extends AbstractTransaction>, List<VerificationRule>> registry = new HashMap<>();
        for (Configuration configuration : configurations) {
            if (registry.putIfAbsent(configuration.transactionType(), configuration.rules()) != null) {
                throw new IllegalArgumentException("Duplicate configuration for " + configuration.transactionType().getName());
            }
        }
        registeredConfigurations = Map.copyOf(registry);
    }

    protected record Configuration(
            Class<? extends AbstractTransaction> transactionType,
            List<VerificationRule> rules) {
        public Configuration {
            Objects.requireNonNull(transactionType, "transactionType");
            rules = List.copyOf(rules);
            if (rules.isEmpty()) {
                throw new IllegalArgumentException("A configuration requires at least one rule");
            }
        }
    }

    public boolean checkSC(AbstractTransaction transaction) {
        List<VerificationRule> rules = rulesFor(transaction);
        return rules != null && !rules.isEmpty() && firstFailedRule(rules, transaction) == null;
    }

    /**
     * Reports the first failed rule. Legacy contracts retain their first-list
     * selection and pass inputs to their rules as in v2.0.
     */
    public VerificationResult verify(AbstractTransaction transaction) {
        List<VerificationRule> rules = rulesFor(transaction);
        if (rules == null) {
            var outcome = transaction == null
                    ? VerificationResult.Outcome.NULL_TRANSACTION
                    : VerificationResult.Outcome.UNREGISTERED_TRANSACTION_TYPE;
            return new VerificationResult(outcome, null);
        }
        if (rules.isEmpty()) {
            return new VerificationResult(VerificationResult.Outcome.NO_RULES_CONFIGURED, null);
        }
        VerificationRule failedRule = firstFailedRule(rules, transaction);
        if (failedRule == null) {
            return new VerificationResult(VerificationResult.Outcome.ACCEPTED, null);
        }
        String id = failedRule.ruleId();
        if (id == null || id.isBlank()) {
            id = failedRule.getClass().getName();
        }
        return new VerificationResult(VerificationResult.Outcome.RULE_FAILED, id);
    }

    private List<VerificationRule> rulesFor(AbstractTransaction transaction) {
        if (registeredConfigurations == null) {
            return Objects.requireNonNull(configurations.get(0));
        }
        return transaction == null ? null : registeredConfigurations.get(transaction.getClass());
    }

    private VerificationRule firstFailedRule(List<VerificationRule> rules, AbstractTransaction transaction) {
        for (VerificationRule rule : rules) {
            if (!rule.runRule(transaction)) {
                return rule;
            }
        }
        return null;
    }
}
