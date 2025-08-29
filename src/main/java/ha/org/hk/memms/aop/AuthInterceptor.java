package ha.org.hk.memms.aop;

import ha.org.hk.memms.annotation.AuthCheck;
import ha.org.hk.memms.annotation.RoleCheck;
import ha.org.hk.memms.constant.ErrorMessage;
import ha.org.hk.memms.pojo.vo.UserInfo;
import ha.org.hk.memms.service.AuthService;
import ha.org.hk.memms.utils.CommonUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;


@Aspect
@Component
public class AuthInterceptor {
    @Autowired
    private AuthService authService;


    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {

        String roles = authCheck.roles();
        UserInfo userInfo = authService.getUserInfo();
        if(CommonUtil.isEmpty(userInfo.getRole()))
            throw new RuntimeException(ErrorMessage.ROLE_NOT_FOUND);
        List<String> userRoleList = Arrays.asList(userInfo.getRole().split(","));

        if (CommonUtil.isNotEmpty(roles)) {
            if (!userRoleList.contains(roles)) {
                throw new RuntimeException(ErrorMessage.PERMISSION_DENIED);
            }
        }

        return joinPoint.proceed();
    }
    @Around("@annotation(roleCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, RoleCheck roleCheck) throws Throwable {

        String roles = roleCheck.accessRole();
        UserInfo userInfo = authService.getUserInfo();
        if(CommonUtil.isEmpty(userInfo.getRole()))
            throw new RuntimeException(ErrorMessage.ROLE_NOT_FOUND);

        List<String> userAccessRoleList = Arrays.asList(userInfo.getAccessRole().split(","));

        if (CommonUtil.isNotEmpty(roles)) {
            if (!userAccessRoleList.contains(roles)) {
                throw new RuntimeException(ErrorMessage.PERMISSION_DENIED);
            }
        }
        return joinPoint.proceed();
    }
}
