package ha.org.hk.memms.enumdata;

import java.util.ArrayList;
import java.util.List;

public enum EquipmentStatus {
    Ready_For_Use("Ready for Use"),
    Out_Of_Service("Out of Service"),
    Pending_Functional_Check("Pending Functional Check");

    private final String displayValue;

    EquipmentStatus(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        EquipmentStatus[] values = EquipmentStatus.values();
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
        EquipmentStatus[] values = EquipmentStatus.values();
        if (position < 0 || position >= values.length) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return values[position].displayValue;
    }

    public static List<String> getByPositions(List<Integer> positions) {
        List<String> result = new ArrayList<String>();

        positions.forEach(
                position -> {
                    result.add(getByPosition(position));
                }
        );
        return result;
    }
}
