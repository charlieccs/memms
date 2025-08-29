package ha.org.hk.memms.enumdata;

import java.util.ArrayList;
import java.util.List;

public enum WorkOrderStatus {

    Unattended("Unattended"),
    Attended("Attended"),
    Pending_Submit("Pending Submit"),
    Pending_Review("Pending Review"),
    Reviewed("Reviewed"),
    On_Hold("On Hold"),
    Pending_Resubmit("Pending Resubmit"),
    Pending_Function_Check("Pending Function Check"),
    Closed("Closed");

    private final String displayValue;

    WorkOrderStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    public static List<String> getArrayByPosition(List<Integer> position) {
        List<String> result = new ArrayList<String>();
        position.stream().forEach(
                positionInt ->{
                    if(positionInt == 2)
                        result.add(Pending_Function_Check.getDisplayValue());
                        result.add(getByPosition(positionInt));
                }
        );
        return result;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getByPosition(Integer position) {
        if(position == null){
            return null;
        }
        WorkOrderStatus[] values = WorkOrderStatus.values();
        if (position < 0 || position >= values.length) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return values[position].displayValue;
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }
        WorkOrderStatus[] values = WorkOrderStatus.values();

        for (int i = 0; i < values.length; i++) {
            if (values[i].getDisplayValue().equals(name)) {
                return String.valueOf(i);
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }
}