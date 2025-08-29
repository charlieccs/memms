package ha.org.hk.memms.controller;

import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.LoginLog;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.service.LoginLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/login_log")
public class LoginLogController {

    @Autowired
    LoginLogService loginLogService;

    @PostMapping("/save")
    public Result<String> save(@RequestBody LoginLog loginLog) throws GenericException {
        log.info("Saving login log");
        return Result.success(loginLogService.save(loginLog));
    }
}
