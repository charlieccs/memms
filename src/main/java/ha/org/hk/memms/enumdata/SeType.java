package ha.org.hk.memms.enumdata;

import java.util.ArrayList;
import java.util.List;

public enum SeType {
    On_Site("On Site"),
    Workshop("Workshop"),
    Remote("Remote"),
    Supplementary("Supplementary"),
    HA_Info("HA Info");

    private final String displayValue;

    SeType(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        SeType[] values = SeType.values();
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
        SeType[] values = SeType.values();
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
