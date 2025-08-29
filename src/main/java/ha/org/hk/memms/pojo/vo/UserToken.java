package ha.org.hk.memms.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserToken {
    private String accessToken;
    private String refreshToken;
    private Map<String, Object> userInfo;
}
