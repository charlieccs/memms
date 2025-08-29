package ha.org.hk.memms.controller;

import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/Email")
public class EmailController {

    @Value("${mail.sendEmail}")
    private boolean sendEmailConfig;

    @Autowired
    EmailService emailService;

    @PostMapping("/email/check")
    public String emailCheckResult(@RequestBody HashMap<String, String> input) throws GenericException {
        try{
            return emailService.sendEmail(input.get("from"), input.get("to"), input.get("subject"), input.get("mailBody"), sendEmailConfig);
        }catch(Exception e){
            throw new GenericException(e.getMessage());
        }
    }
}
