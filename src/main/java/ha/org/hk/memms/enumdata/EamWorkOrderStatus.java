package ha.org.hk.memms.enumdata;

import java.util.*;

public enum EamWorkOrderStatus {
    Cancelled("Cancelled"),
    Complete("Complete"),
    Complete_Pending_Close("Complete - Pending Close"),
    On_Hold("On Hold"),
    Rejected("Rejected"),
    Released("Released"),
    Unreleased("Unreleased"),
    Closed("Closed");


    private final String displayValue;

    EamWorkOrderStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        EamWorkOrderStatus[] values = EamWorkOrderStatus.values();
        for (int i = 0; i < values.length; i++) {
            if (values[i].getDisplayValue().equals(name)) {
                return String.valueOf(i);
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }

    public static String getByPosition(Integer position) {
        if(position == null){
            return null;
        }
        EamWorkOrderStatus[] values = EamWorkOrderStatus.values();
        if (position < 0 || position >= values.length) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return values[position].displayValue;
    }

    public static List<String> getArrayByPosition(List<Integer> position){
        List<String> result = new ArrayList<String>();
        position.stream().forEach(
                positionInt -> result.add(getByPosition(positionInt))
        );
        return result;
    }
}
