"""Add the same reserve transaction to temporary copies of both revisions."""
import subprocess
import tempfile
from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
TRANSACTION = """package sContracts;

public final class TransactionReserve extends Transaction {
    public TransactionReserve(double quantity, double surplus) {
        super(quantity, surplus, 0, 0, 0, 100, 200);
    }
}
"""

with tempfile.TemporaryDirectory() as temporary:
    directory = Path(temporary)
    archive = subprocess.check_output(["git", "archive", "v1.1", "src"], cwd=ROOT)
    baseline = directory / "v1.1"
    baseline.mkdir()
    subprocess.run(["tar", "-xf", "-"], input=archive, cwd=baseline, check=True)
    prototype = directory / "prototype"
    shutil.copytree(ROOT / "src", prototype / "src")

    for version in (baseline, prototype):
        contracts = version / "src/sContracts"
        (contracts / "TransactionReserve.java").write_text(TRANSACTION)
        transaction = contracts / "Transaction.java"
        transaction.write_text(transaction.read_text().replace(
            "permits TransactionIn, TransactionCross, TransactionGrid",
            "permits TransactionIn, TransactionCross, TransactionGrid, TransactionReserve"))

        contract = contracts / "ExchangeEnergyContract.java"
        original = contract.read_text()
        if version == baseline:
            extended = original.replace(
                "i <= 2", "i <= 3", 1).replace(
                "        configurations.get(2).add(rulesList.get(4));",
                "        configurations.get(2).add(rulesList.get(4));\n"
                "        configurations.get(3).add(rulesList.get(1));\n"
                "        configurations.get(3).add(rulesList.get(2));")
            extended = extended.rstrip()[:-1] + """
    public boolean checkSC(TransactionReserve transaction) {
        boolean correct = false;
        for (VerificationRule rule : configurations.get(3)) {
            correct = rule.runRule(transaction);
            if (!correct) break;
        }
        return correct;
    }
}
"""
        else:
            extended = original.replace(
                "new Configuration(TransactionCross.class,",
                "new Configuration(TransactionReserve.class, List.of(positiveQuantity, sufficientSurplus)),\n"
                "            new Configuration(TransactionCross.class,")
        assert extended != original
        contract.write_text(extended)
        classes = version / "classes"
        classes.mkdir()
        sources = sorted(str(path) for path in (version / "src").rglob("*.java"))
        client = version / "FourthTypeClient.java"
        shutil.copyfile(ROOT / "experiments/FourthTypeClient.java.fixture", client)
        subprocess.run(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main", "-d", str(classes),
                        *sources, str(client)], check=True)
        print(f"{version.name}: {extended.count('boolean checkSC(') - original.count('boolean checkSC(')} "
              "additional verification overloads", flush=True)
        subprocess.run(["java", "-cp", str(classes), "FourthTypeClient"], check=True)
