package ha.org.hk.memms.aop;


import ha.org.hk.memms.annotation.ActionDone;
import ha.org.hk.memms.pojo.entity.ActivityLog;
import ha.org.hk.memms.repository.ActivityLogRepository;
import ha.org.hk.memms.service.AuthService;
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
import ha.org.hk.memms.pojo.vo.*;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
public class ActionLogAspect {
    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Around("@annotation(actionDone)" )
    public Object manageActionLog(ProceedingJoinPoint joinPoint, ActionDone actionDone ) throws Throwable {
        if (((Result)joinPoint.proceed()).getCode() == 1 ){
            saveActivityLog(joinPoint, actionDone);
        }
        return joinPoint.proceed();
    }

    private void saveActivityLog(ProceedingJoinPoint joinPoint, ActionDone actionDone ) throws Throwable {
        String action = actionDone.actions();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();
        ActivityLog activityLog = new ActivityLog();
        String input = "".equals(getPayload(request))? getRequestParam(joinPoint):getPayload(request);
        String output = joinPoint.proceed().toString().substring(0,Math.min( joinPoint.proceed().toString().length(),500));
        activityLog.setAction(action);
        activityLog.setInput(input);
        activityLog.setResult(output);
        activityLog.setTimestamp(new Date());
        activityLog.setOperatedBy(((Map<String, Object>)ThreadLocalUtil.get()).get("name").toString());
        System.out.println(activityLog);
        activityLogRepository.save(activityLog);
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
