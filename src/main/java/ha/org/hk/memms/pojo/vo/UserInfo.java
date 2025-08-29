package ha.org.hk.memms.pojo.vo;

import lombok.Data;

@Data
public class UserInfo {
    private String corpId;
    private String name;
    private String DisplayName;
    private String email;
    private String role;
    private String accessRole;
    private Integer staffId;
    private String company;
}