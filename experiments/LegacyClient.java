import sContracts.*;
class LegacyClient {
    public static void main(String[] args) {
        var contract = new ExchangeEnergyContract();
        if (!contract.checkSC(new TransactionGrid(500,1000,2500,0,10,100,2000,2000))
                || !contract.checkSC(new TransactionCross(500,1000,2500,0,10,100,200,1000,2000))) {
            throw new AssertionError("Expected both valid transactions to pass");
        }
        System.out.println("Legacy binary: PASS");
    }
}
