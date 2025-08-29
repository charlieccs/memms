package ha.org.hk.memms.controller;

import ha.org.hk.memms.pojo.entity.MaintVendor;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.service.MaintVendorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/maintVendor")
@Slf4j
public class maintVendorController {

    @Autowired
    private MaintVendorService maintVendorService;

    @GetMapping("/getAllVendors")
    public Result<Map<String, String>> getAllVendors() {
        try {
            log.info("getAllVendors");
            return Result.success(maintVendorService.getAllVendors().stream()
                    .collect(Collectors.toMap(MaintVendor::getVendorCode, MaintVendor::getVendorName)));
        } catch (Exception e) {
            log.error("Failed to get all vendors", e);
            return Result.error("Failed to get all vendors");
        }
    }
}