package ha.org.hk.memms.enumdata;

public enum NextFollowUpDetails {
    ON_SITE_SERVICE("On Site Service"),
    OFF_SITE("Off Site"),
    OTHERS("Others (State in remarks)");

    private final String displayValue;

    NextFollowUpDetails(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getByPosition(Integer position) {
        if(position == null){
            return null;
        }
        NextFollowUpDetails[] values = NextFollowUpDetails.values();
        if (position < 0 || position >= values.length) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return values[position].getDisplayValue();
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        NextFollowUpDetails[] values = NextFollowUpDetails.values();
        for (int i = 0; i < values.length; i++) {
            if (values[i].getDisplayValue().equals(name)) {
                return String.valueOf(i);
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }
}