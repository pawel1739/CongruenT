package testSC;

import sContracts.TransactionIn;
import sContracts.TransactionCross;
import sContracts.TransactionGrid;
import congruenT.AbstractConfigSC;
import congruenT.AbstractTransaction;
import java.util.ArrayList;
/************************************
 *  Author: Tomasz Górski
 *  e-mail: tomasz.gorski@ieee.org
 ************************************/
public class TestExchangeEnergySC extends AbstractTestConfigSC {
    public void initiateTransactions() {
        transactions.clear();
        for (int i = 0; i <= 2; i++) transactions.add(new ArrayList<>());
        // TransactionIn
        transactions.get(0).add(new TransactionIn(500.0, 1000.0, 2500.0, 0.0, 10.0, 100, 200));
        transactions.get(0).add(new TransactionIn(500.0, 1000.0, 2500.0, 0.0, 10.0, 100, 100));
        transactions.get(0).add(new TransactionIn(0.0, 1000.0, 2500.0, 0.0, 10.0, 100, 200));
        transactions.get(0).add(new TransactionIn(500.0, 100.0, 2500.0, 0.0, 10.0, 100, 200));
        // TransactionGrid
        transactions.get(1).add(new TransactionGrid(500.0, 1000.0, 2500.0, 0.0, 10.0, 100, 2000, 2000));
        transactions.get(1).add(new TransactionGrid(500.0, 1000.0, 2500.0, 0.0, 10.0, 2000, 2000, 2000));
        transactions.get(1).add(new TransactionGrid(0.0, 1000.0, 2500.0, 0.0, 10.0, 100, 2000, 2000));
        transactions.get(1).add(new TransactionGrid(500.0, 100.0, 2500.0, 0.0, 10.0, 100, 2000, 2000));
        transactions.get(1).add(new TransactionGrid(500.0, 1000.0, 2500.0, 0.0, 10.0, 100, 2000, 3000));
        // TransactionCross
        transactions.get(2).add(new TransactionCross(500.0, 1000.0, 2500.0, 0.0, 10.0, 100, 200, 1000, 2000));
        transactions.get(2).add(new TransactionCross(500.0, 1000.0, 2500.0, 0.0, 10.0, 100, 200, 2000, 2000));
        transactions.get(2).add(new TransactionCross(500.0, 1000.0, 2500.0, 0.0, 10.0, 100, 100, 1000, 2000));
        transactions.get(2).add(new TransactionCross(0.0, 1000.0, 2500.0, 0.0, 10.0, 100, 200, 1000, 2000));
        transactions.get(2).add(new TransactionCross(500.0, 100.0, 2500.0, 0.0, 10.0, 100, 200, 1000, 2000));
        transactions.get(2).add(new TransactionCross(500.0, 1000.0, 250.0, 0.0, 10.0, 100, 200, 1000, 2000));
    }
    public void runTestSuite(AbstractConfigSC contract) {
        System.out.println("Smart contract: " + contract.getClass().getTypeName());
        for (ArrayList<AbstractTransaction> group : transactions) {
            for (int i = 0; i < group.size(); i++) {
                runTest(contract, group.get(i), i, i == 0);
            }
        }
    }
}
