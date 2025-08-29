package ha.org.hk.memms.service;

import ha.org.hk.memms.component.JwtComponent;
import ha.org.hk.memms.component.UserLdapTemplate;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.LdapPerson;
import ha.org.hk.memms.pojo.entity.UserProfile;
import ha.org.hk.memms.pojo.vo.UserInfo;
import ha.org.hk.memms.pojo.vo.UserToken;
import ha.org.hk.memms.repository.UserProfileRepository;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AuthService {


    @Value("${memms.userLdap.isEnable:}")
    private String isCheckLdap;
    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private JwtComponent jwtComponent;

    @Autowired
    private UserLdapTemplate userLdapTemplate;

    public List<LdapPerson> test(String user, String password) throws Exception {
        List<LdapPerson> ldapPeople = userLdapTemplate.auth(user, password);
//            if (ldapPeople.size() == 0) {
//                log.error("Invalid user login");
//                throw new GenericException("Invalid user login");
//            }
        return ldapPeople;
    }

    public UserToken login(String user, String password) throws Exception {
        try {
            LdapPerson ldapProfile = null;

//            ldap validation
            if("Y".equalsIgnoreCase(isCheckLdap)){
                List<LdapPerson> ldapPeople = userLdapTemplate.auth(user, password);
                if (ldapPeople.size() == 0) {
                    log.error("Invalid User Login");
                    throw new GenericException("Invalid User Login");
                }

                ldapProfile = ldapPeople.get(0);
            }
            //user profile validation
            UserProfile userProfile = userProfileRepository.findByUserId(user);
//            if (userProfile == null) {
//                throw new GenericException("User Role Not Found");
//            }

            //test
            if (user.contains("test")) {
                throw new GenericException("Invalid User Login");
            }

            Map<String, Object> map = new HashMap<>();
            map.put("corpId", user);
            String defaultRole = "Ward";
            if(userProfile == null){
                map.put("role", defaultRole);
            }else{

                if(!userProfile.getRole().contains("Ward")){
                    map.put("role", userProfile.getRole().concat(",").concat(defaultRole));
                }else{
                    map.put("role", userProfile.getRole());
                }
            }


            if("Y".equalsIgnoreCase(isCheckLdap)){
                map.put("name",ObjectUtils.isEmpty(ldapProfile.getFullName())?"":ldapProfile.getFullName());
                map.put("displayName", ObjectUtils.isEmpty(ldapProfile.getDisplayName())?"":ldapProfile.getDisplayName());
                map.put("email", ObjectUtils.isEmpty(ldapProfile.getEmail())?"":ldapProfile.getEmail());
            }else{
                map.put("name", "Herman Mun Cheung LAU ");
                map.put("displayName", "Herman Mun Cheung LAU Dr, NTEC CSC(D&AH)/BBH/SCH/SH HCE");
                map.put("email", "lml630dummy@dummyha.org.hk");
            }
            map.put("accessRole", "Internal");
            UserToken userToken = new UserToken(jwtComponent.generateAccessToken(map), jwtComponent.generateRefreshToken(map), map);
            return userToken;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw e;
        }
    }


    public String logout(String token) throws GenericException {
        Map<String, Object> map = jwtComponent.parseAccessToken(token);
        return "Logout successful";
    }

    //user info
    public UserInfo getUserInfo() {
        UserInfo userInfo = new UserInfo();
        Map<String, Object> map = ThreadLocalUtil.get();
        userInfo.setCorpId((String) map.get("corpId"));
        userInfo.setName((String) map.get("name"));
        userInfo.setDisplayName((String) map.get("displayName"));
        userInfo.setRole((String) map.get("role"));
        userInfo.setEmail((String) map.get("email"));
        userInfo.setAccessRole((String) map.get("accessRole"));
        userInfo.setStaffId((Integer) map.get("staffId"));
        userInfo.setCompany((String) map.get("company"));
        return userInfo;
    }

    public String refreshToken(String refreshToken) {
        Map<String, Object> map = jwtComponent.parseRefreshToken(refreshToken);
        return jwtComponent.generateAccessToken(map);
    }
}
