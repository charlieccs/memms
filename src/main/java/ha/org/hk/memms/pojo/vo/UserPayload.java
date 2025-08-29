package ha.org.hk.memms.pojo.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserPayload implements Serializable {
    private static final long serialVersionUID = 1L;
    private String user;
    private String pwd;
}
