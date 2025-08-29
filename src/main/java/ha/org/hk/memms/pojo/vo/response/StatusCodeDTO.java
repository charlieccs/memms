package ha.org.hk.memms.pojo.vo.response;

public class StatusCodeDTO {
    private final String itemCode;
    private final String itemDescription;

    public StatusCodeDTO(String itemCode, String itemDescription) {
        this.itemCode = itemCode;
        this.itemDescription = itemDescription;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getItemDescription() {
        return itemDescription;
    }
}