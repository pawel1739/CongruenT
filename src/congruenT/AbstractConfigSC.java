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
        if (registeredConfigurations == null) {
            return checkRules(configurations.get(0), transaction);
        }
        if (transaction == null) {
            return false;
        }
        List<VerificationRule> rules = registeredConfigurations.get(transaction.getClass());
        return rules != null && checkRules(rules, transaction);
    }

    private boolean checkRules(List<VerificationRule> rules, AbstractTransaction transaction) {
        boolean correct = false;
        for (VerificationRule rule : rules) {
            correct = rule.runRule(transaction);
            if (!correct) {
                break;
            }
        }
        return correct;
    }
}
