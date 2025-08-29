package ha.org.hk.memms.service;


import ha.org.hk.memms.EmailTemplate;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.MaintStaff;
import ha.org.hk.memms.pojo.vo.MaintStaffPayload;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.UserInfo;
import ha.org.hk.memms.pojo.vo.request.ModifyPasswordRequest;
import ha.org.hk.memms.pojo.vo.response.GetAllVendorResponse;
import ha.org.hk.memms.repository.EmailTemplateRepository;
import ha.org.hk.memms.repository.MaintStaffRepository;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.mail.MessagingException;
import javax.transaction.Transactional;
import java.beans.FeatureDescriptor;
import java.security.SecureRandom;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class MaintStaffService {

    private static final Logger log = LoggerFactory.getLogger(MaintStaffService.class);

    @Autowired
    private AuthService authService;
    @Autowired
    MaintStaffRepository maintStaffRepository;

    @Resource(name = "restTemplate")
    private RestTemplate restTemplate;

    @Resource(name = "unSSLRestTemplate")
    private RestTemplate unSSLRestTemplate;

    @Autowired
    private EmailService emailService;

    @Value("${restTemplate.dmzDomain}")
    private String dmzDomain;
    @Value("${restTemplate.userCreateUrl}")
    private String userCreateUrl;
    @Value("${restTemplate.userDeleteUrl}")
    private String userDeleteUrl;
    @Value("${restTemplate.userUpdateUrl}")
    private String userUpdateUrl;
    @Value("${restTemplate.userUpdatePasswordUrl}")
    private String userUpdatePasswordUrl;
    @Value("${restTemplate.userForgotPasswordUrl}")
    private String userForgotPasswordUrl;
    @Value("${mail.sendEmail}")
    private boolean sendEmailConfig;
    @Value("${mail.emailDomain}")
    private String sendEmailDomain;
    @Value("${api.key}")
    private String expectedApiKey;


    @Value("${restTemplate.ssl}")
    private String isEnableSsl;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
    @Autowired
    private EmailTemplateRepository emailTemplateRepository;

    public Result<Object> createUser(MaintStaffPayload createPayload) throws GenericException, MessagingException {
        if (!ObjectUtils.isEmpty(maintStaffRepository.findByStaffNumIgnoreCase(createPayload.getStaffNum())) ||
                !ObjectUtils.isEmpty(maintStaffRepository.findByEmailIgnoreCase(createPayload.getEmail()))) {
            throw new GenericException("External user already exists");
        }
        createPayload.setPassword(generatePassword(12));

       if(addUser(createPayload)){
            addMaintStaff(createPayload);

           EmailTemplate emailTemplate = emailTemplateRepository.findById(2).orElse(null);
           if (emailTemplate == null) {
               return Result.error("Email template not found");
           }
           String emailBody = emailTemplate.getEmailBody();
           emailBody = emailBody.replace("{User}", createPayload.getStaffNum());
           emailBody = emailBody.replace("{NewPassword}", createPayload.getPassword());

           emailService.sendEmail(sendEmailDomain, createPayload.getEmail(), "Password Reset Request", emailBody, sendEmailConfig);

       }else{
           throw new GenericException("Ldap user create fail");
       }
        return null;
    }

    public boolean addUser(MaintStaffPayload createPayload) throws GenericException {
        try {
            String url = dmzDomain + userCreateUrl;

            // Create headers
            HttpHeaders headers = new HttpHeaders();
            String accessToken = ((HashMap<String, String>) ThreadLocalUtil.get()).get("Authorization");
            log.info("accessToken: " + accessToken);
            headers.set("Authorization", accessToken);
            // Create the request entity
            HttpEntity<MaintStaffPayload> requestEntity = new HttpEntity<>(createPayload, headers);
            return sendRequestToDmz(url, requestEntity).getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            throw new GenericException("Ldap user create fail: " + e.getMessage());
        }
    }

    @Transactional
    public void removeUser(String staffNum) throws GenericException {
        try {
            if (!removeUserViaApi(staffNum)) {
                throw new GenericException("Ldap user delete fail");
            }
            maintStaffRepository.deleteByStaffNum(staffNum);
        } catch (Exception e) {
            throw new GenericException(e.getMessage());
        }
    }

    public boolean removeUserViaApi(String staffNum) throws GenericException {
        try {
            String url = dmzDomain + userDeleteUrl + staffNum;

            // Create headers
            HttpHeaders headers = new HttpHeaders();
            String accessToken = ((HashMap<String, String>) ThreadLocalUtil.get()).get("Authorization");
            log.info("accessToken: " + accessToken);
            headers.set("Authorization", accessToken);

            // Create the request entity
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(headers);

            return sendRequestToDmz(url, requestEntity).getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            throw new GenericException("Ldap user delete fail: " + e.getMessage());
        }
    }

    private void addMaintStaff(MaintStaffPayload createPayload) throws GenericException {
        try{
            MaintStaff newUser = new MaintStaff();
            UserInfo adminUserInfo = authService.getUserInfo();
            if (createPayload != null) {
                BeanUtils.copyProperties(createPayload, newUser);
            }else throw new GenericException("Payload is null");
            newUser.setCreatedBy(adminUserInfo.getName());
            newUser.setCreatedDtm(new Date());
            newUser.setModifiedBy(adminUserInfo.getName());
            newUser.setModifiedDtm(new Date());
            newUser.setLoginAttempt(0);
            maintStaffRepository.save(newUser);
        }catch (Exception e){
            e.printStackTrace();
            throw new GenericException("Create maintenance staff fail");
        }
    }

    public void modifyPassword(ModifyPasswordRequest modifyPasswordRequest) throws GenericException {
            String url = dmzDomain + userUpdatePasswordUrl + "?userId=" + modifyPasswordRequest.getUserId() +
                    "&oldPassword=" + modifyPasswordRequest.getOldPassword() + "&newPassword=" + modifyPasswordRequest.getNewPassword();

            // Create headers
            HttpHeaders headers = new HttpHeaders();

            // Create the request entity
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(headers);

            MaintStaff user = maintStaffRepository.findByStaffNumIgnoreCase(modifyPasswordRequest.getUserId());

            // Send the request using sendRequestToDmz method
            ResponseEntity<Map> responseEntity = sendRequestToDmz(url, requestEntity);
        Map responseBody = responseEntity.getBody();
        if (responseBody != null && responseBody.get("status") != null && responseBody.get("status").equals(-1)) {
            user.setLoginAttempt(user.getLoginAttempt() + 1);
            maintStaffRepository.save(user);
            throw new GenericException("Your password is incorrect. Please type again");
        }

            // Update password_modified_dtm
            if (user != null) {
                user.setPasswordModifiedDtm(new Date());
                maintStaffRepository.save(user);
            } else {
                throw new GenericException("User not found");
            }

            log.info("ModifyPassword Success");
    }

    public void modifyPasswordDMZ(String userId, boolean successModification, String apiKey) throws GenericException {

        if (!expectedApiKey.equals(apiKey)) {
            throw new GenericException("Invalid API key");
        }

        MaintStaff user = maintStaffRepository.findByStaffNumIgnoreCase(userId);

        if(!successModification){
            user.setLoginAttempt(user.getLoginAttempt() + 1);
            maintStaffRepository.save(user);
            throw new GenericException("Your password is incorrect. Please type again");
        }

        // Update password_modified_dtm
        if (user != null) {
            user.setPasswordModifiedDtm(new Date());
            user.setLoginAttempt(0);
            maintStaffRepository.save(user);
        } else {
            throw new GenericException("User not found");
        }

        log.info("ModifyPassword Success");
    }


    public void editUser(MaintStaffPayload payload) throws GenericException {
    modifyMaintStaff(payload);
    try {
        if (!updateUser(payload)) {
            throw new GenericException("Modify Ldap user fail");
        }
    } catch (Exception e) {
        throw new GenericException("Modify Ldap user fail: " + e.getMessage());
    }
}

    public boolean updateUser(MaintStaffPayload payload) throws GenericException {
        try {
            String url = dmzDomain + userUpdateUrl;

            // Create headers
            HttpHeaders headers = new HttpHeaders();
            String accessToken = ((HashMap<String, String>) ThreadLocalUtil.get()).get("Authorization");
            log.info("accessToken: " + accessToken);
            headers.set("Authorization", accessToken);

            // Create the request entity
            HttpEntity<MaintStaffPayload> requestEntity = new HttpEntity<>(payload, headers);

            return sendRequestToDmz(url, requestEntity).getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            throw new GenericException("Ldap user update fail: " + e.getMessage());
        }
    }

    private void modifyMaintStaff(MaintStaffPayload payload) throws GenericException {
        UserInfo adminUser = authService.getUserInfo();
        MaintStaff existedMaintStaff = maintStaffRepository.findByStaffNumIgnoreCase(payload.getStaffNum());
        if (ObjectUtils.isEmpty(existedMaintStaff)){
            throw new GenericException("Staff num not exist");
        }
        BeanUtils.copyProperties(payload, existedMaintStaff, getNullPropertyNames(payload));
        existedMaintStaff.setModifiedDtm(new Date());
        existedMaintStaff.setModifiedBy(adminUser.getName());
        try{
            maintStaffRepository.save(existedMaintStaff);
        }catch (Exception e){
            throw new GenericException("MaintStaff update fail");
        }
    }

    public static String[] getNullPropertyNames(Object source) {
        final BeanWrapper wrappedSource = new BeanWrapperImpl(source);
        return Stream.of(wrappedSource.getPropertyDescriptors())
                .map(FeatureDescriptor::getName)
                .filter(propertyName -> wrappedSource.getPropertyValue(propertyName) == null)
                .toArray(String[]::new);
    }

    private MaintStaff findMaintStaff(String staffNum) throws GenericException {
        MaintStaff userProfile = maintStaffRepository.findByStaffNumIgnoreCase(staffNum);
        if (userProfile == null) {
            throw new GenericException("user information not found");
        }
        return userProfile;
    }
    public MaintStaff getUser(String userId) throws GenericException {
        return findMaintStaff(userId);
    }

    private ResponseEntity<Map> sendRequestToDmz(String url, HttpEntity<?> requestEntity) {
        ResponseEntity<Map> response = null;
        if (isEnableSsl.equals("N"))
            response = restTemplate.exchange("http://" + url, HttpMethod.POST, requestEntity, Map.class);
        else
            response = unSSLRestTemplate.exchange("https://" + url, HttpMethod.POST, requestEntity, Map.class);

        return response;
    }


    public Integer checkLoginAttempts(String userId) throws GenericException {
        MaintStaff user = this.getUser(userId);
        if(user.getLoginAttempt() >= 4){
            lockUser(user);
            return 0;
        }else{
            increaseLoginAttempts(user);
            return 1;
        }
    }

    private void lockUser(MaintStaff user) {
        user.setStatus("Lock");
        maintStaffRepository.save(user);
    }

    public void unlockUser(String userId, String staffStatus){
        updateMaintStaffStatus(userId, staffStatus);
    }

    private void updateMaintStaffStatus(String userId, String status) {
        MaintStaff user = maintStaffRepository.findByStaffNumIgnoreCase(userId);
        user.setStatus(status);
        user.setModifiedDtm(new Date());
        user.setModifiedBy( ((HashMap<String,String>) ThreadLocalUtil.get()).get("corpId"));
        maintStaffRepository.save(user);
    }

    private void increaseLoginAttempts(MaintStaff user) {
        user.setLoginAttempt(user.getLoginAttempt() + 1);
        maintStaffRepository.save(user);
    }

    public GetAllVendorResponse getAllUsers(Pageable pageable) {
        Page<MaintStaff> page = maintStaffRepository.findAll(pageable);
        GetAllVendorResponse response = new GetAllVendorResponse();
        response.setTotalRecords((int) page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setMaintStaffList(page.getContent());
        return response;
    }

    public Result<String> forgetPassword(String email, String staffNum) throws GenericException, MessagingException {
        MaintStaff user = maintStaffRepository.findByEmailIgnoreCaseAndStaffNumIgnoreCase(email, staffNum);
        if (user == null) {
            throw new GenericException("No user found with the provided email or staff number");
        }
        String newPassword = generatePassword(12);

        String url = dmzDomain + userForgotPasswordUrl + "?userId=" + user.getStaffNum() + "&newPassword=" + newPassword;

        // Create headers
        HttpHeaders headers = new HttpHeaders();
/*        String accessToken = ((HashMap<String, String>) ThreadLocalUtil.get()).get("Authorization");
        log.info("accessToken: " + accessToken);
        headers.set("Authorization", accessToken);*/

        // Create the request entity
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(headers);

        // Send the request using sendRequestToDmz method
        if (!sendRequestToDmz(url, requestEntity).hasBody()) {
            return Result.error("Password reset request failed");
        }

        EmailTemplate emailTemplate = emailTemplateRepository.findById(1).orElse(null);
        if (emailTemplate == null) {
            return Result.error("Email template not found");
        }

        String emailBody = emailTemplate.getEmailBody();
        emailBody = emailBody.replace("{User}", user.getStaffNum());
        emailBody = emailBody.replace("{NewPassword}", newPassword);

        // Update password_modified_dtm
        user.setPasswordModifiedDtm(new Date());
        maintStaffRepository.save(user);

        log.info(emailBody);

        emailService.sendEmail(sendEmailDomain, user.getEmail(), "Password Reset Request", emailBody, sendEmailConfig);

        return Result.success("Password reset request successfully");

    }

    public static String generatePassword(int length) {
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(CHARACTERS.length());
            password.append(CHARACTERS.charAt(index));
        }

        return password.toString();
    }


    public String getUserIdByEmailOrStaffNum(String email, String staffNum, String apiKey) throws GenericException {

        if (!expectedApiKey.equals(apiKey)) {
            throw new GenericException("Invalid API key");
        }

        MaintStaff user = maintStaffRepository.findByEmailIgnoreCaseAndStaffNumIgnoreCase(email, staffNum);
        if (user == null) {
            throw new GenericException("No user found with the provided email or staff number");
        }

        return user.getStaffNum();
    }

    public Result resetPasswordSendEmail(String newPassword,String staffNum, String apiKey)throws GenericException, MessagingException {

        if (!expectedApiKey.equals(apiKey)) {
            throw new GenericException("Invalid API key");
        }

        EmailTemplate emailTemplate = emailTemplateRepository.findById(1).orElse(null);
        if (emailTemplate == null) {
            return Result.error("Email template not found");
        }

        MaintStaff user = maintStaffRepository.findByStaffNumIgnoreCase(staffNum);

        String emailBody = emailTemplate.getEmailBody();
        emailBody = emailBody.replace("{User}", user.getStaffNum());
        emailBody = emailBody.replace("{NewPassword}", newPassword);

        log.info(emailBody);

        emailService.sendEmail(sendEmailDomain, user.getEmail(), "Password Reset Request", emailBody, sendEmailConfig);

        // Update password_modified_dtm
        user.setLoginAttempt(0);
        user.setPasswordModifiedDtm(null);
        maintStaffRepository.save(user);

        return Result.success("Password reset request successfully");
    }
}
