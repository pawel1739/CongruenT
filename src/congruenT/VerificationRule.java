package congruenT;
/************************************
 *  Author: Tomasz Górski
 *  e-mail: tomasz.gorski@ieee.org
 ************************************/
public interface VerificationRule {
    public abstract boolean runRule(AbstractTransaction tr);

    /**
     * Rules may override this method to supply a stable, domain-specific identifier.
     */
    default String ruleId() {
        return getClass().getName();
    }
}

