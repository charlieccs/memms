package ha.org.hk.memms.constant;

import lombok.AllArgsConstructor;

import java.util.Objects;

@AllArgsConstructor
public enum RiskLevelEnum {
    RISK_NA("N/A", "0"),

    RISK_I("I", "1"),

    RISK_II("II", "2"),

    RISK_III("III", "3"),

    RISK_IV("IV", "4");


    private final String label;
    private final String value;

    public String getLabel() {
        return label;
    }

    public String getValue() {
        return value;
    }

    public static RiskLevelEnum getByValue(String value) {

        for (RiskLevelEnum r : RiskLevelEnum.values()) {
            if (r.value.equals(value)) {
                return r;
            }
        }

        return null;
    }

    public static String getLabelByValue(String value) {
        try {
            String label = Objects.requireNonNull(getByValue(value)).getLabel();
            return label;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
