package ha.org.hk.memms.constant;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum DocumentStatusEnum {
    ACTIVE("A"),
    INACTIVE("I");
    
    private final String value;
    
    
    public String getValue() {
        return value;
    }


}
