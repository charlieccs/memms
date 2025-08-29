package ha.org.hk.memms.pojo.vo;

import ha.org.hk.memms.annotation.VaildInput;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.Pattern;


@Data
public class MaintStaffPayload {
    @VaildInput
    private String staffNum;
    @VaildInput
    private String firstName;
    @VaildInput
    private String lastName;
    @VaildInput
    private String maintenanceBody;
    @VaildInput
    private String jobTitle;
    @VaildInput
    private String email;
    private Integer phoneNum;
    //@VaildInput
    private String password;
    @VaildInput
    private String status;
}
