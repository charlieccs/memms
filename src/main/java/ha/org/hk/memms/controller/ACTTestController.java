package ha.org.hk.memms.controller;

import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.request.WorkOrderNumberReq;
import ha.org.hk.memms.pojo.vo.response.ServiceEventRecord;
import ha.org.hk.memms.service.ServiceEventService;
import ha.org.hk.memms.service.WorkOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/ACTTest")
public class ACTTestController {
    @Autowired
    private ServiceEventService serviceEventService;

    @Autowired
    private WorkOrderService workOrderService;

    @Value("${api.key}")
    private String expectedApiKey;

    @PostMapping(value = "/deleteData")
    public Result<String> deleteData(@RequestHeader("x-api-key") String apiKey, @RequestParam Integer WONum) throws GenericException {
        // Validate API key
        if (!expectedApiKey.equals(apiKey)) {
            throw new GenericException("Invalid API key");
        }

        workOrderService.deleteWorkOrderByNumber(WONum);
        serviceEventService.deleteByWorkOrderNumber(WONum);
        System.out.println("data deleted");
        return Result.success("The deletion is successful");
    }
}
