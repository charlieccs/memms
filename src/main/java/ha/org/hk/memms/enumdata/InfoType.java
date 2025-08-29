package ha.org.hk.memms.enumdata;

public enum InfoType {
    General_Information("General Information"),
    On_Site_Inspection_Comments("On site inspection comments");

    private final String displayValue;

    public String getDisplayValue() {
        return displayValue;
    }

    InfoType(String displayValue) {
        this.displayValue = displayValue;
    }

    public static String getByPosition(Integer position) {
        if(position == null){
            return null;
        }
        InfoType[] values = InfoType.values();
        if (position < 0 || position >= values.length) {
            throw new IllegalArgumentException("Invalid position: " + position);
        }
        return values[position].getDisplayValue();
    }

    public static String getPositionByName(String name) {
        if(name == null || name.isEmpty()){
            return null;
        }

        InfoType[] values = InfoType.values();
        for (int i = 0; i < values.length; i++) {
            if (values[i].getDisplayValue().equals(name)) {
                return String.valueOf(i);
            }
        }
        throw new IllegalArgumentException("Invalid name: " + name);
    }
}
