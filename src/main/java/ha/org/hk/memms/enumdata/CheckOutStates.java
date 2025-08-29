package ha.org.hk.memms.enumdata;

public enum CheckOutStates {
    Equipment_Health_Check_Complete("Equipment Health Check Complete"),
    Equipment_Health_Check_Failed("Equipment Health Check Failed"),
    Defer_Equipment_Health_Check("Defer Equipment Health Check");

    private final String displayValue;

    CheckOutStates(String displayValue) {
        this.displayValue = displayValue;
    }
}
