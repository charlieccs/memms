package ha.org.hk.memms.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LdapPerson {
    private String sAMAccountName;
    private String fullName;
    private String displayName;
    private String department;
    private String tel;
    private String email;
    private String location;
    private String title;
    private String unit;
    private String hospital;
}
