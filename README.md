# CongruenT

The package provides an implementation of the CongruenT smart contract pattern for checking multiple transaction types. An explicit declaration of verification rules ensures their reuse in various smart contracts. The package delivers a standard method for verifying transactions in a smart contract. 

## The package structure

The package structure includes the abstract layer, which is a reusable component that can be utilized in smart contract development projects.

The abstract layer of the CongruenT package consists of the following classes:
* ``AbstractConfigSC`` class --- an abstract class of a smart contract that verifies multiple types of transactions. The class operates on multiple configurations of verification rules, each of which corresponds to one type of transaction verified by this smart contract.
* ``VerificationRule`` interface --- an interface for a verification rule in a smart contract configuration.
* ``AbstractTransaction`` class --- an abstract class of a general transaction.

The verification function is implemented in the abstract layer. This way, the software exposes a uniform interface while hiding the business logic of actual smart contracts.

## Package classes

The figure below presents the UML Class diagram with abstract classes in the CongruenT package.
<p align="center">
  <img src="UML-Class-diagram.png" alt="UML Class diagram" width="350">
</p>

## Checking transactions

The figure below shows the UML Sequence diagram for the ``checkSC()`` method invocation in the abstract layer.
<p align="center">
  <img src="UML-Sequence-diagram.png" alt="UML Class diagram" width="400">
</p>

The energy-exchange example registers an ordered list of verification rules
for each supported concrete transaction class. The shared `checkSC()` method
selects a configuration from the transaction's runtime class and stops at
the first failed rule. A null transaction or an unregistered class returns
`false`. A concrete contract can register a new transaction type without
adding a verification overload.

The existing `TransactionGrid` and `TransactionCross` overloads delegate
to the shared verifier so clients compiled against v1.1 can still call those
entry points. The UML sequence diagram above documents the v1.1 flow.

## Illustrative example

The ``ExchangeEnergyContract`` was implemented as an example of a smart contract validating multiple transaction types. The smart contract validates the following transaction classes: ``TransactionIn``, ``TransactionGrid``, and ``TransactionCross``.

Six classes of verification rules have been created, which are needed in the ``ExchangeEnergyContract`` smart contract class:
* ``QuantityGreaterThanZero`` class --- a verification rule that checks whether the energy quantity is greater than zero,
* ``SourceAndTargetCommunitiesDiffer`` class --- a verification rule that checks whether the source and the target communities are different,
* ``SourceDiffersFromTarget`` class --- a verification rule that checks whether the source and the target are different,
* ``SourceSurplusGreaterEqualQuantity`` class --- a verification rule that checks whether the source surplus is greater than or equal to the energy quantity,
* ``TargetEqualsGrid`` class --- a verification rule that checks whether the target is the energy grid,
* ``TargetNeedGreaterEqualQuantity`` class --- a verification rule that checks whether the target energy need is greater than or equal to the energy quantity.

The figure below presents the UML Class diagram showing the concrete smart contract with verification rule classes.
<p align="center">
  <img src="UML-Class-diagram-concreteSC.png" alt="UML Class diagram - concrete smart contract" width="700">
</p>

For each type of transaction, a different set of verification rules is checked, managed by the appropriate configuration.

For transaction type ``TransactionIn``, the following rules are checked: ``SourceDiffersFromTarget``, ``QuantityGreaterThanZero``, ``SourceSurplusGreaterEqualQuantity``.

Moreover, for transaction type ``TransactionGrid``, the following rules are examined: ``SourceDiffersFromTarget``, ``QuantityGreaterThanZero``, ``SourceSurplusGreaterEqualQuantity``, ``TargetEqualsGrid``.

Whereas for transaction type ``TransactionCross``, the following rules are verified: ``SourceAndTargetCommunitiesDiffer``, ``SourceDiffersFromTarget``, ``QuantityGreaterThanZero``, ``SourceSurplusGreaterEqualQuantity``, ``TargetNeedGreaterEqualQuantity``.

## Tests

Using the SmarTS v2.0 package, for the ``ExchangeEnergyContract`` smart contract class, the ``TestExchangeEnergySC`` testing class was implemented, which inherits from the ``AbstractTestConfigSC`` class. The ``TestExchangeEnergySC`` class implements the ``initiateTransactions()`` method, which invokes all the necessary transaction classes to test all types of verified transactions. According to the ``k+1`` testing method, for a smart contract with k verification rules, k+1 test transactions must be prepared. For each transaction type, one test transaction contains correct values for all verification rules. The next k transactions contain correct values for k-1 verification rules and one incorrect value for one verification rule. In each of these k test transactions, a different parameter is set to an incorrect value to test each verification rule individually. In the case of the ``ExchangeEnergyContract`` smart contract, there are three transaction types with the following numbers of verification rules: TransactionIn - 3, TransactionGrid - 4, TransactionCross - 5. Therefore, a total of 15 test transactions was prepared.

## Running the Example

The package and example were implemented in IntelliJ IDEA Community Edition.

To test the smart contract's functionality for the three transaction types under consideration, run the ``RunTestSuite`` class.

The figure below shows the results of executing the test suite for the ``ExchangeEnergyContract`` smart contract, verifying the ``TransactionIn`` and ``TransactionGrid`` transaction types.

<p align="center">
  <img src="RunTestSuite.png" alt="Test results" width="400">
</p>

The tests run all test cases for all transaction types verified by the ``ExchangeEnergyContract`` smart contract. The figure above shows only a fragment of the test execution for the ``TransactionIn`` and ``TransactionGrid`` transaction kinds. The entire execution outcome includes test results for all transaction types, including the ``TransactionCross`` transaction type.

## Verification diagnostics in CongruenT v2.1

Existing clients can continue calling `checkSC(transaction)` for a boolean
decision. To receive a structured outcome, call `verify(transaction)`.

```java
import congruenT.VerificationResult;
import sContracts.ExchangeEnergyContract;
import sContracts.TransactionGrid;

class VerifyGridTransaction {
    public static void main(String[] args) {
        var contract = new ExchangeEnergyContract();
        var transaction = new TransactionGrid(500, 1000, 2500, 0, 10, 100, 2000, 3000);
        VerificationResult result = contract.verify(transaction);
        System.out.println(result.outcome());      // RULE_FAILED
        System.out.println(result.failedRuleId()); // vRules.TargetEqualsGrid
    }
}
```

The example has a positive quantity and sufficient source surplus. Its
target identifier differs from the grid identifier, so the grid-target
rule rejects the transaction. The verifier stops at the first rejection
in the configured order. In registry mode, `verify()` distinguishes null
inputs and unregistered runtime classes. Legacy configurations retain the
first-list behavior, and an empty legacy list reports `NO_RULES_CONFIGURED`.

Custom rules can override `ruleId()` to return a stable identifier.
The default and the fallback for a null or blank identifier are the rule's
Java class name. `checkSC()` makes its decision without reading this metadata.

### Convert a library-lending rejection into a user message

The library-lending example uses application-defined identifiers. The
calling application can retain the identifier in its logs and choose
the wording it displays to the borrower:

```java
static String loanMessage(congruenT.VerificationResult result) {
    if (result.accepted()) {
        return "Loan request accepted.";
    }
    if (result.outcome() != congruenT.VerificationResult.Outcome.RULE_FAILED) {
        return "The loan request could not be verified.";
    }
    return switch (result.failedRuleId()) {
        case "COPY_AVAILABLE" -> "This copy is unavailable.";
        case "BORROWER_WITHIN_LIMIT" -> "You have reached the borrowing limit.";
        default -> "The loan request was rejected.";
    };
}
```

Pass the result of `verify(request)` to `loanMessage()`. The verifier
returns the identifier of the first failed rule in the configured order.
In the [library-lending checks](experiments/LibraryLendingChecks.java),
reversing two failing rules changes which message applies and the request
is rejected in both orders.

## Reproduce the validation

From the repository root, run `bash experiments/run-validation.sh` with
Java 21 (including the `jdk.compiler` module), Python 3, Git, and Bash.
The script also needs the upstream `v1.1` tag. To fetch it if needed:

```bash
git fetch https://github.com/drGorski/CongruenT.git tag v1.1
bash experiments/run-validation.sh
```

The script replays the 15 published cases, checks legacy calls, and compares
adding a fourth transaction type in temporary copies. It checks the
structured outcomes for each published input and tests how reordering two
failing rules changes the reported reason. It also checks termination after
the first failure and keeps Boolean decisions independent of rule identifiers.
The five library-lending runs check caller-defined identifiers, the loan
limit boundary, exact invocation order, and agreement with `checkSC()`.
