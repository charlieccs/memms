package ha.org.hk.memms.controller;

import ha.org.hk.memms.annotation.Login;
import ha.org.hk.memms.constant.ErrorMessage;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.UserInfo;
import ha.org.hk.memms.pojo.vo.UserPayload;
import ha.org.hk.memms.pojo.vo.UserToken;
import ha.org.hk.memms.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.json.JSONParser;
import org.apache.tomcat.util.json.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;


@RestController
@RequestMapping("/auth")
@Slf4j
public class AuthController extends BaseController {
    @Autowired
    private AuthService authService;

    @Login(type = "Log in")
    @PostMapping("/login")
    public Result<UserToken> login(@RequestBody UserPayload userPayload) throws Exception {
        if (userPayload.getUser() == null || userPayload.getPwd() == null) {
            log.error(ErrorMessage.INVALID_LOGIN);
            return Result.error(ErrorMessage.INVALID_LOGIN);
        }

        UserToken userToken = authService.login(userPayload.getUser().toLowerCase(), userPayload.getPwd());
        return Result.success(userToken);

    }

    @PostMapping("/P2/login")
    public Result<UserToken> loginForP2(@RequestBody UserPayload userPayload) throws Exception {
        if (userPayload.getUser() == null || userPayload.getPwd() == null) {
            log.error(ErrorMessage.INVALID_LOGIN);
            return Result.error(ErrorMessage.INVALID_LOGIN);
        }


            UserToken userToken = authService.login(userPayload.getUser().toLowerCase(), userPayload.getPwd());
            return Result.success(userToken);

    }

    @GetMapping("/login-user")
    public Result<UserInfo> loginUser() {
        return Result.success(authService.getUserInfo());
    }

    @PostMapping("/logout")
    public Result logout(String token, HttpServletResponse response) {

        try {
            String ret = authService.logout(token);
            response.setHeader("Authorization", "");
            return Result.success(ret);
        } catch (GenericException e) {
            log.error(e.getMessage());
            return Result.error(ErrorMessage.INVALID_TOKEN);
        }
    }

    @PostMapping("/refresh")
    public Result<String> refreshToken(@RequestBody String input) {
        HashMap<String, String> inputJson = null;
        try {
            inputJson = (HashMap<String, String>) new JSONParser(input).parse();
        } catch (ParseException e) {
            return Result.error("Invalid request format");
        }
        String refreshToken =inputJson.get("refreshToken");
        if (refreshToken == null) {
            return Result.error("Refresh token is required");
        }
        return Result.success(authService.refreshToken(refreshToken));
    }
}
