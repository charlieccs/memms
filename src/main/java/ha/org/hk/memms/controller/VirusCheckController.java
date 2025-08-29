package ha.org.hk.memms.controller;

import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.service.VirusCheckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

@Slf4j
@RestController
@RequestMapping("/checkVirus")
public class VirusCheckController {

    @Autowired
    private VirusCheckService virusCheckService;

    @PostMapping()
    public Result<Boolean> virusChecking(@RequestBody MultipartFile file) throws NoSuchAlgorithmException, IOException, KeyManagementException {
        return Result.success(virusCheckService.virusScan(file));
    }
}
