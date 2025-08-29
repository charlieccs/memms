package ha.org.hk.memms.service;

import ha.org.hk.memms.EmailTemplate;
import ha.org.hk.memms.repository.EmailTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class EmailTemplateService {
    @Autowired
    private EmailTemplateRepository emailTemplateRepository;

    public boolean updateEmailBody(Integer templateId, String newBody) {
        Optional<EmailTemplate> optionalTemplate = emailTemplateRepository.findById(templateId);
        if (optionalTemplate.isPresent()) {
            EmailTemplate template = optionalTemplate.get();
            template.setEmailBody(newBody);
            emailTemplateRepository.save(template);
            return true;
        }
        return false;
    }

    public boolean insertEmailTemplate(Integer templateId, String emailTitle, String emailBody) {
        if (emailTemplateRepository.existsById(templateId)) {
            return false;
        }
        EmailTemplate template = new EmailTemplate();
        template.setId(templateId);
        template.setEmailTitle(emailTitle);
        template.setEmailBody(emailBody);
        emailTemplateRepository.save(template);
        return true;
    }
}
