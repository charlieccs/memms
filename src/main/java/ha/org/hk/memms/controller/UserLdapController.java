package ha.org.hk.memms.controller;

import ha.org.hk.memms.component.UserLdapTemplate;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.LdapPerson;
import ha.org.hk.memms.pojo.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ldapUser")
public class UserLdapController {

    @Autowired
    public UserLdapTemplate userLdapComponent;

    @GetMapping("/auth")
    public Result auth(@RequestParam(value = "corpId") String corpId,@RequestParam(value = "pwd") String pwd) throws Exception {
        System.out.println("corpId: " + corpId + " pwd: " + pwd);
        List<LdapPerson> ldapPersonList = userLdapComponent.auth(corpId, pwd);
        return Result.success(ldapPersonList);
    }

    @PostMapping("/authtest")
    public Result authtest(String corpId, String pwd) throws Exception {
        System.out.println("corpId: " + corpId + " pwd: " + pwd);
        List<LdapPerson> ldapPersonList = userLdapComponent.auth(corpId, pwd);
        return Result.success(ldapPersonList);
    }

    @PostMapping ("/authtestfind")
    public Result authtestfind(String corpId){
        List<LdapPerson> ldapPersonList;
        try {
            ldapPersonList = userLdapComponent.findByCorpId(corpId);
        } catch (Exception e){
            return Result.error(e.getMessage());
        }
        return Result.success(ldapPersonList);
    }

    @GetMapping("/test")
    public Result test(){
        List<LdapPerson> ldapPersonList;
        try {
            ldapPersonList = userLdapComponent.findByKeyword("test");
        } catch (Exception e){
            return Result.error(e.getMessage());
        }
        return Result.success(ldapPersonList);
    }
}
