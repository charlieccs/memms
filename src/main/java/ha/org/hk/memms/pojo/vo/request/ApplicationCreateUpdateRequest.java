package ha.org.hk.memms.pojo.vo.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class ApplicationCreateUpdateRequest {

    private String firstName;

    private String lastName;

    private String maintenanceBody;

    private String jobTitle;

    private String staffNum;

    private String email;

    private Integer phoneNum;

    private String applicantRemarks;
}