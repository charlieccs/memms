package ha.org.hk.memms.controller;

import ha.org.hk.memms.annotation.AuthCheck;
import ha.org.hk.memms.annotation.ActionDone;
import ha.org.hk.memms.annotation.Login;
import ha.org.hk.memms.annotation.RoleCheck;
import ha.org.hk.memms.constant.AccessRoleConstant;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.MainStaffInfo;
import ha.org.hk.memms.pojo.entity.MaintStaff;
import ha.org.hk.memms.pojo.entity.MaintVendor;
import ha.org.hk.memms.pojo.vo.MaintStaffPayload;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.request.GetAllVendorRequest;
import ha.org.hk.memms.pojo.vo.request.ModifyPasswordRequest;
import ha.org.hk.memms.pojo.vo.response.GetAllVendorResponse;
import ha.org.hk.memms.repository.MaintStaffRepository;
import ha.org.hk.memms.service.MaintStaffService;
import ha.org.hk.memms.service.MaintVendorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.validation.annotation.Validated;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.transaction.Transactional;
import java.util.Date;
import javax.validation.Valid;
import java.util.Objects;

@RestController
@Validated
@RequestMapping("/ext/user")
@Slf4j
public class MaintStaffController extends BaseController{

    @Autowired
    MaintVendorService maintVendorService;
    @Autowired
    MaintStaffService maintStaffService;
    @Value("${api.key}")
    private String expectedApiKey;
    @Autowired
    private MaintStaffRepository maintStaffRepository;

    @PostMapping("/get")
    public Result<MainStaffInfo> getExternalUser(@RequestParam String userId, @RequestHeader("x-api-key") String apiKey){
        return Result.success(getSvrExternalUser(userId, apiKey));
    }
    @PostMapping("/svr/get")
    public MainStaffInfo getSvrExternalUser(@RequestParam String userId, @RequestHeader("x-api-key") String apiKey) {
        try {
            // Validate API key
            if (!expectedApiKey.equals(apiKey)) {
                throw new GenericException("Invalid API key");
            }

            MaintStaff user = maintStaffService.getUser(userId);
            if(user.getLoginAttempt()!=0) user.setLoginAttempt(0);
            maintStaffRepository.save(user);
            MaintVendor vendor = maintVendorService.getMaintVendorInfoByName(user.getMaintenanceBody());
            MainStaffInfo userInfo = new MainStaffInfo();
            BeanUtils.copyProperties(user, userInfo);

            if (vendor != null) {
                BeanUtils.copyProperties(vendor, userInfo);
            }
            return userInfo;
        } catch (Exception e) {
            log.error("Error fetching MaintStaff", e);
            return null;
        }
    }

    @PostMapping("/getAll")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result<GetAllVendorResponse> getAllUser(@RequestBody GetAllVendorRequest request) {
        try {
            Pageable pageable = Pageable.unpaged();
            int pageSize = request.getPageSize() != null ? request.getPageSize() : Integer.MAX_VALUE; // Default to show all
            int pageNumber = request.getPageNumber() != null || request.getPageNumber() > 0 ? request.getPageNumber() : 0; // Default to first page
            pageable = PageRequest.of(pageNumber, pageSize);

            if ((request.getOrderBy() != null && request.getOrderType() == null) || (request.getOrderBy() == null && request.getOrderType() != null)) {
                throw new GenericException("Both orderBy and orderType must be provided for ordering");
            } else if (request.getOrderBy() != null && request.getOrderType() != null) {
                String sortBy = request.getOrderBy() == 1 ? "maintenanceBody" : "staffNum";
                Sort.Direction sortDirection = request.getOrderType() == 1 ? Sort.Direction.DESC : Sort.Direction.ASC;
                if (pageable.isPaged()) {
                    pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(sortDirection, sortBy));
                } else {
                    pageable = PageRequest.of(0, Integer.MAX_VALUE, Sort.by(sortDirection, sortBy));
                }
            }
            // Fetch paginated and sorted data
            return Result.success(maintStaffService.getAllUsers(pageable));
        } catch (Exception e) {
            log.error("Error fetching MaintStaff", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result createExternalUser (@RequestBody @Valid MaintStaffPayload createPayload) {
        try {
            maintStaffService.createUser(createPayload);
        }catch (Exception e){
           return Result.error(e.getMessage());
        }
        return Result.success("External User created");
    }

    @PostMapping("/forgotPassword")
    public Result forgetPassword(@RequestParam String email, @RequestParam String staffNum) throws MessagingException, GenericException {
        return maintStaffService.forgetPassword(email, staffNum);
    }

    @PostMapping("/getStaffNum")
    public Result<String> getUserId(@RequestParam String email, @RequestParam String staffNum,  @RequestHeader("x-api-key") String apiKey) {
        try {
            String userId = maintStaffService.getUserIdByEmailOrStaffNum(email, staffNum, apiKey);
            return Result.success(userId);
        } catch (GenericException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/resetPasswordSendEmail")
    public Result resetPasswordSendEmail(@RequestParam String newPassword, @RequestParam String staffNum, @RequestHeader("x-api-key") String apiKey) {
        try {
            return maintStaffService.resetPasswordSendEmail(newPassword, staffNum, apiKey);
        } catch (GenericException | MessagingException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/modifyPassword")
    public Result modifyPassword(ModifyPasswordRequest modifyPasswordRequest) {
        String response = null;
        try {
           maintStaffService.modifyPassword(modifyPasswordRequest);
        } catch (GenericException e) {
            return Result.error(e.getMessage());
        }
        return Result.success(response);
    }

    @PostMapping("/modifyPasswordDMZ")
        public Result modifyPassword(@RequestParam String userId, @RequestParam Boolean successModification,  @RequestHeader("x-api-key") String apiKey) {
        String response = null;
        try {
            maintStaffService.modifyPasswordDMZ(userId,successModification, apiKey);
        } catch (GenericException e) {
            return Result.error(e.getMessage());
        }
        return Result.success(response);
    }

    @PostMapping("/update")
    //@RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result editExternalUser (@RequestBody MaintStaffPayload payload) {
        try {
            maintStaffService.editUser(payload);
        }catch (Exception e){
           return Result.error(e.getMessage());
        }
        return Result.success("External User modified");
    }

    @Transactional
    @PostMapping("/delete")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result removeExternalUser (@RequestParam String userId) {
        try {
            maintStaffService.removeUser(userId);
        }catch (Exception e){
           return Result.error(e.getMessage());
        }
        return Result.success("External User removed");
    }

    @PostMapping("/checkLoginAttempts")
    public Integer checkLoginAttempts(@RequestParam String userId) {
        try {
            return maintStaffService.checkLoginAttempts(userId);
        } catch (Exception e) {
            log.error("Error fetching MaintStaff", e);
            return null;
        }
    }

    @PostMapping("/checkPasswordModifiedDtm")
    public Date checkPasswordModifiedDtm(@RequestParam String userId) {
        try {
            MaintStaff user = maintStaffService.getUser(userId);
            if (user == null) {
                throw new GenericException("User does not exist");
            }
            return user.getPasswordModifiedDtm();
        } catch (Exception e) {
            log.error("Error fetching MaintStaff", e);
            return null;
        }
    }

    @PostMapping("/staffStatusOperation")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    @AuthCheck(roles = "Admin")
    public Result unlock(@RequestParam String userId, @RequestParam String staffStatus) throws GenericException {
        maintStaffService.unlockUser(userId, staffStatus);
        return Result.success("Vendor User unlocked");
    }
}
