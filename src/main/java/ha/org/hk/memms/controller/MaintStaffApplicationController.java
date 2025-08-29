package ha.org.hk.memms.controller;

import ha.org.hk.memms.annotation.RoleCheck;
import ha.org.hk.memms.constant.AccessRoleConstant;
import ha.org.hk.memms.pojo.entity.MaintStaffApplication;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.request.ApplicationCreateUpdateRequest;
import ha.org.hk.memms.pojo.vo.request.MaintStaffApplicationFilter;
import ha.org.hk.memms.pojo.vo.response.MaintStaffApplicationFilterResponse;
import ha.org.hk.memms.service.MaintStaffApplicationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/maintStaffApplication")
@Slf4j
public class MaintStaffApplicationController {

    @Autowired
    private MaintStaffApplicationService maintStaffApplicationService;

    @PostMapping("/submitApplication")
    public Result<MaintStaffApplication> submitApplication(@RequestBody ApplicationCreateUpdateRequest application) {
        try {
            // Logic to submit the application
            MaintStaffApplication submittedApplication = maintStaffApplicationService.save(application);
            return Result.success(submittedApplication);
        } catch (Exception e) {
            log.error("Error submitting application", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/updateApplication/{appRefId}")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result<MaintStaffApplication> updateApplication(@RequestBody ApplicationCreateUpdateRequest application, @PathVariable Integer appRefId) {
        try {
            // Logic to update the application
            MaintStaffApplication updatedApplication = maintStaffApplicationService.update(application, appRefId);
            return Result.success(updatedApplication);
        } catch (Exception e) {
            log.error("Error updating application", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/delete/{appRefId}")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result deleteApplication(@PathVariable Integer appRefId) {
        try {
            // Logic to delete the application
            maintStaffApplicationService.delete(appRefId);
            return Result.success();
        } catch (Exception e) {
            log.error("Error deleting application", e);
            return Result.error(e.getMessage());
        }
    }


    @PostMapping("/listApplication")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result<MaintStaffApplicationFilterResponse> getApplications(@RequestBody MaintStaffApplicationFilter filter) {
        try {
            // Logic to get the list of applications
            MaintStaffApplicationFilterResponse applications = maintStaffApplicationService.findAll(filter);
            return Result.success(applications);
        } catch (Exception e) {
            log.error("Error getting applications", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/details/{appRefId}")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result<MaintStaffApplication> viewApplicationDetails(@PathVariable Integer appRefId) {
        try {
            // Logic to get the application details
            MaintStaffApplication application = maintStaffApplicationService.findById(appRefId);
            return Result.success(application);
        } catch (Exception e) {
            log.error("Error getting application details", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/approve/{appRefId}")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result<MaintStaffApplication> approveApplication(@PathVariable Integer appRefId,@RequestBody Map<String, String> remarksInput) {
        try {
            // Logic to approve the application
            String remarks = remarksInput.get("remarks");
            MaintStaffApplication approvedApplication = maintStaffApplicationService.approve(appRefId, remarks);
            return Result.success(approvedApplication);
        } catch (Exception e) {
            log.error("Error approving application", e);
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/disapprove/{appRefId}")
    @RoleCheck(accessRole = AccessRoleConstant.INTERNAL)
    public Result<MaintStaffApplication> disapproveApplication(@PathVariable Integer appRefId, @RequestBody Map<String, String> remarksInput) {
        try {
            // Logic to disapprove the application
            String remarks = remarksInput.get("remarks");
            MaintStaffApplication disapprovedApplication = maintStaffApplicationService.disapprove(appRefId, remarks);
            return Result.success(disapprovedApplication);
        } catch (Exception e) {
            log.error("Error disapproving application", e);
            return Result.error(e.getMessage());
        }
    }
}