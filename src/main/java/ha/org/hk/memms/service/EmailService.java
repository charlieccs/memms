package ha.org.hk.memms.service;

import ha.org.hk.memms.exception.GenericException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Properties;
@Service
@Slf4j
public class EmailService {
    @Value("${mail.smtp.host}")
    private String smtpHost;
    @Value("${mail.smtp.port}")
    private String smtpPort;
    @Value("${mail.smtp.ssl.trust}")
    private String smtpSSL;
    @Value("${mail.smtp.starttls.enable}")
    private String smtpStartTLSEnable;
    @Value("${mail.smtp.username}")
    private String smtpServerUser;
    @Value("${mail.smtp.starttls.required}")
    private String smtpStartTLSRequired;
    @Value("${mail.smtp.socketFactory.fallback}")
    private String socketFallback;
    @Value("${mail.smtp.auth}")
    private String smtpAuthEnable;

    public String sendEmail(String from, String to, String subject, String mailBody, boolean sendEmailConfig) throws GenericException, MessagingException {
        if(!sendEmailConfig){
            return "The Email has been sent successfully!";
        }else
        {JavaMailSenderImpl javaMailSenderImpl = emailServerProps();

        try {
            MimeMessage mimeMessage = javaMailSenderImpl.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);
            mimeMessageHelper.setFrom(from);
            mimeMessageHelper.setTo(to);
            mimeMessageHelper.setSubject(subject);
            mimeMessageHelper.setText(mailBody, true);
            javaMailSenderImpl.send(mimeMessage);
            log.info("Sent email from: {}, to: {}, subject: {}, body: {}", from, to, subject, mailBody);
            log.info("Result: " + mimeMessage.toString());
            return mimeMessage.toString();
        }catch (Exception e){
            log.error("Failed to send email from: {}, to: {}, subject: {}, body: {}", from, to, subject, mailBody);
            return "Failed to send email";
        }}
    }

    private JavaMailSenderImpl emailServerProps() throws GenericException {
        Properties prop = new Properties();
        JavaMailSenderImpl javaMailSenderImpl = new JavaMailSenderImpl();
        prop.put("mail.smtp.host", smtpHost);
        javaMailSenderImpl.setHost(smtpHost);
        prop.put("mail.smtp.port", smtpPort);
        javaMailSenderImpl.setPort(Integer.parseInt(smtpPort));
        prop.put("mail.smtp.ssl.trust", smtpSSL);
        prop.put("mail.smtp.starttls.enable", smtpStartTLSEnable);
//        prop.put("username", smtpServerUser);
//        javaMailSenderImpl.setUsername(smtpServerUser);
//        prop.put("password",smtpPassword);
//        javaMailSenderImpl.setPassword(smtpPassword);
        prop.put("mail.smtp.starttls.required", smtpStartTLSRequired);
        prop.put("mail.smtp.socketFactory.fallback", socketFallback);
        prop.put("mail.smtp.auth", smtpAuthEnable);


        javaMailSenderImpl.setProtocol("smtp");
        javaMailSenderImpl.setDefaultEncoding("UTF-8");
        javaMailSenderImpl.setJavaMailProperties(prop);

        return javaMailSenderImpl;
    }
}