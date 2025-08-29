package ha.org.hk.memms.enumdata;

public enum FollowUpActions {
    NOT_Required("NOT Required"),
    Further_Follow_Up("Further Follow Up"),
    Put_WO_on_Hold("Put WO on Hold");

    private final String displayValue;

    FollowUpActions(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getByPosition(Integer position) {
        if(position == null){
            return null;
        }
        FollowUpActions[] values = FollowUpActions.values();
        if (position < 0 || position >= values.length) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return values[position].getDisplayValue();
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        FollowUpActions[] values = FollowUpActions.values();
        for (int i = 0; i < values.length; i++) {
            if (values[i].getDisplayValue().equals(name)) {
                return String.valueOf(i);
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }
}