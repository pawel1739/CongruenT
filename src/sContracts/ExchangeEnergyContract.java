package sContracts;

import congruenT.AbstractConfigSC;
import congruenT.VerificationRule;
import vRules.*;
import java.util.List;

/************************************
 *  Author: Tomasz Górski
 *  e-mail: tomasz.gorski@ieee.org
 ************************************/
public final class ExchangeEnergyContract extends AbstractConfigSC {
    public ExchangeEnergyContract() {
        super(energyConfigurations());
    }

    private static Configuration[] energyConfigurations() {
        VerificationRule distinctEndpoints = new SourceDiffersFromTarget();
        VerificationRule positiveQuantity = new QuantityGreaterThanZero();
        VerificationRule sufficientSurplus = new SourceSurplusGreaterEqualQuantity();

        return new Configuration[] {
            new Configuration(TransactionIn.class,
                    List.of(distinctEndpoints, positiveQuantity, sufficientSurplus)),
            new Configuration(TransactionGrid.class,
                    List.of(distinctEndpoints, positiveQuantity, sufficientSurplus, new TargetEqualsGrid())),
            new Configuration(TransactionCross.class,
                    List.of(new SourceAndTargetCommunitiesDiffer(), distinctEndpoints, positiveQuantity,
                            sufficientSurplus, new TargetNeedGreaterEqualQuantity()))
        };
    }

    // Retain the v1.1 method descriptors for already compiled clients.
    public boolean checkSC(TransactionGrid transaction) {
        return super.checkSC(transaction);
    }

    public boolean checkSC(TransactionCross transaction) {
        return super.checkSC(transaction);
    }
}
