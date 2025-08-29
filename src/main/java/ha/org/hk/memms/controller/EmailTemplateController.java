package ha.org.hk.memms.controller;

import ha.org.hk.memms.service.EmailTemplateService;
import ha.org.hk.memms.pojo.vo.request.EmailTemplateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/emailTemplate")
public class EmailTemplateController {
    @Autowired
    private EmailTemplateService emailTemplateService;

    @PutMapping("/update/{templateId}")
    public ResponseEntity<String> updateEmailBody(
            @PathVariable Integer templateId,
            @RequestBody String newBody) {
        boolean updated = emailTemplateService.updateEmailBody(templateId, newBody);
        if (updated) {
            return ResponseEntity.ok("Email body updated successfully.");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/insert")
    public ResponseEntity<String> insertEmailTemplate(@RequestBody EmailTemplateRequest request) {
        boolean inserted = emailTemplateService.insertEmailTemplate(
            request.getTemplateId(),
            request.getEmailTitle(),
            request.getEmailBody()
        );
        if (inserted) {
            return ResponseEntity.ok("Email template inserted successfully.");
        } else {
            return ResponseEntity.badRequest().body("Template with this ID already exists.");
        }
    }
}
