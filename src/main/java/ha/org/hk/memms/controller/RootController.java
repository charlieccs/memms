package ha.org.hk.memms.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class RootController {

    @GetMapping("/healthcheck")
    public String getHealthCheckResult() {
        return "healthy";
    }

    @GetMapping("/version")
    public String version() {
        return "1.0.3";
    }
}
