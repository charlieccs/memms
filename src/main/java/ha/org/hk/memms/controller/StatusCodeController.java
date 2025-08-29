package ha.org.hk.memms.controller;

import ha.org.hk.memms.pojo.vo.response.StatusCodeDTO;
import ha.org.hk.memms.service.StatusCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/status_code")
public class StatusCodeController {

    @Autowired
    private StatusCodeService statusCodeService;

    @GetMapping("/getStatusCode")
    public Map<String, List<StatusCodeDTO>> getStatusCode() {
        log.info("getStatusCode");
        return statusCodeService.getAllStatusCodes();
    }

/*    @Autowired
    private CacheManager cacheManager;

    @GetMapping("/getCacheStatusCode")
    public Map<String, List<StatusCodeDTO>> getCacheStatusCode() {
        Cache.ValueWrapper cacheWrapper = cacheManager.getCache("statusCodeCache").get("statusCodes");
        Map<String, List<StatusCodeDTO>> statusCodeMap = null;
        if (cacheWrapper != null) {
            log.info("Cache is not null");
            Object cacheValue = cacheWrapper.get();
            if (cacheValue instanceof Map) {
                statusCodeMap = (Map<String, List<StatusCodeDTO>>) cacheValue;
                log.info("Cache: {}", statusCodeMap);
            } else {
                log.warn("Cache value is not of expected type");
            }
        }
        return statusCodeMap;
    }*/
}
