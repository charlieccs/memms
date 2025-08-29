package ha.org.hk.memms.aop;


import ha.org.hk.memms.annotation.ActionDone;
import ha.org.hk.memms.annotation.Login;
import ha.org.hk.memms.pojo.entity.ActivityLog;
import ha.org.hk.memms.pojo.entity.LoginLog;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.UserInfo;
import ha.org.hk.memms.pojo.vo.UserToken;
import ha.org.hk.memms.repository.ActivityLogRepository;
import ha.org.hk.memms.repository.LoginLogRepository;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.WebUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;

@Aspect
@Component
public class LoginLogAspect {
    @Autowired
    private LoginLogRepository loginLogRepository;

    @Around("@annotation(login)" )
    public Object manageActionLog(ProceedingJoinPoint joinPoint, Login login ) throws Throwable {
        if (((Result)joinPoint.proceed()).getCode() == 1 ){
            saveLoginLog(joinPoint, login);
        }
        return joinPoint.proceed();
    }

    private void saveLoginLog(ProceedingJoinPoint joinPoint, Login login ) throws Throwable {
        String type = login.type();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        String clientIp = request.getRemoteAddr();
        String clientDevice = request.getHeader("User-Agent");
        Result response = (Result)joinPoint.proceed();

        if (response.getCode() == 1){
            Map<String, Object> userInfo = ((UserToken) response.getData()).getUserInfo();
            LoginLog log = new LoginLog();
            log.setLoginDevice(clientDevice);
            log.setIpLocation(clientIp);
            log.setType(type);
            log.setUser(userInfo.get("corpId").toString());
            log.setTimestamp(new Date());
            loginLogRepository.save(log);
        }

    }

    private String getRequestParam(ProceedingJoinPoint joinPoint) {
        String requestParam = "";
        String[] paramNames = ((MethodSignature)joinPoint.getSignature()).getParameterNames();
        Object[] paramValues = joinPoint.getArgs();

        for (String paramName : paramNames) {
            if (Arrays.asList(paramNames).indexOf(paramName)!=0)
                requestParam = requestParam + "&&";
            requestParam = requestParam + paramName + "=" +  paramValues[Arrays.asList(paramNames).indexOf(paramName)];
        }
        return requestParam;
    }

    private String getPayload(HttpServletRequest request) {
        ContentCachingRequestWrapper wrapper = WebUtils.getNativeRequest(request, ContentCachingRequestWrapper.class);
        if (wrapper != null) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                try {
                    int length = Math.min(buf.length, 500);
                    return new String(buf, 0, length, wrapper.getCharacterEncoding());
                } catch (UnsupportedEncodingException ex) {
                    return "[unknown]";
                }
            }
        }
        return "";
    }
}
