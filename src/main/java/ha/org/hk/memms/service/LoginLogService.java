package ha.org.hk.memms.service;

import ha.org.hk.memms.pojo.entity.LoginLog;
import ha.org.hk.memms.pojo.entity.MaintStaff;
import ha.org.hk.memms.repository.LoginLogRepository;
import ha.org.hk.memms.repository.MaintStaffRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoginLogService {

    @Autowired
    LoginLogRepository loginLogRepository;

    @Autowired
    MaintStaffRepository maintStaffRepository;


    public String save(LoginLog loginLog) {
        try {
            loginLogRepository.save(loginLog);
            MaintStaff maintStaff = maintStaffRepository.findByStaffNum(loginLog.getUser());
            maintStaff.setLastLoginDatetime(loginLog.getTimestamp());
            maintStaffRepository.save(maintStaff);
            log.info("Login log saved successfully");
            return "success";
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
