package ha.org.hk.memms.enumdata;

public enum ServiceStatus {
    CM_Complete("CM Complete"),
    CM_Pending_Completion("CM Pending Completion"),
    PM_Complete("PM Complete"),
    PM_Pending_Completion("PM Pending Completion"),
    PM_Failed("PM Failed");

    private final String displayValue;

    ServiceStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getByPosition(Integer position) {
        if(position == null){
            return null;
        }
        ServiceStatus[] values = ServiceStatus.values();
        if (position < 0 || position >= values.length) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return values[position].displayValue;
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        ServiceStatus[] values = ServiceStatus.values();
        for (int i = 0; i < values.length; i++) {
            if (values[i].getDisplayValue().equals(name)) {
                return String.valueOf(i);
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }
}