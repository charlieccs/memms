package ha.org.hk.memms.enumdata;

public enum SeStatus {
    Checked_In("Checked In"),
    Checked_Out("Checked Out"),
    Await_Collect("Await Collect"),
    Collected("Collected"),
    In_Progress("In Progress"),
    Await_Return("Await Return"),
    Returned("Returned"),
    Pending_Checkout("Pending Checkout");


    private final String displayValue;

    SeStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        SeStatus[] values = SeStatus.values();
        for (int i = 0; i < values.length; i++) {
            if (values[i].getDisplayValue().equals(name)) {
                return String.valueOf(i);
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }
}
