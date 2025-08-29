package ha.org.hk.memms.service;

import ha.org.hk.memms.pojo.entity.MaintStaffApplication;
import ha.org.hk.memms.pojo.vo.MaintStaffPayload;
import ha.org.hk.memms.pojo.vo.request.ApplicationCreateUpdateRequest;
import ha.org.hk.memms.pojo.vo.request.MaintStaffApplicationFilter;
import ha.org.hk.memms.pojo.vo.response.MaintStaffApplicationFilterResponse;
import ha.org.hk.memms.repository.MaintStaffApplicationRepository;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import javax.transaction.Transactional;
import java.security.SecureRandom;
import java.util.*;

@Service
@Slf4j
public class MaintStaffApplicationService {

    @Autowired
    private MaintStaffApplicationRepository maintStaffApplicationRepository;

    @Autowired
    MaintStaffService maintStaffService;

    private final SecureRandom random = new SecureRandom();

    public MaintStaffApplication save(ApplicationCreateUpdateRequest application) {
        try {

            String email = application.getEmail();
            if (!email.matches("^[^@\\s]+@[^@\\s]+$")) {
                throw new Exception("Invalid email format");
            }

            Optional<MaintStaffApplication> existingApplication = maintStaffApplicationRepository.findByEmail(email);
            if (existingApplication.isPresent()) {
                throw new Exception("An application with the same email already exists");
            }

            MaintStaffApplication newApplication = new MaintStaffApplication();
            if(application!=null){
                BeanUtils.copyProperties(application, newApplication);
            }
            newApplication.setStatus("In Progress");

            // Generate a random 8-digit number for applicationRefId
            int randomNumber = 10000000 + random.nextInt(90000000);
            newApplication.setApplicationRefId(randomNumber);
            String corpId = "Visitor";
            newApplication.setCreatedBy(corpId);
            newApplication.setModifiedBy(corpId);
            newApplication.setCreatedDtm(new Date());
            newApplication.setModifiedDtm(new Date());

            return maintStaffApplicationRepository.save(newApplication);
        } catch (Exception e) {
            log.error("Error saving application", e);
            throw new RuntimeException(e.getMessage());
        }
    }

    public MaintStaffApplication update(ApplicationCreateUpdateRequest application, Integer appRefId) throws Exception {
        try {
            if (appRefId == null) {
                throw new IllegalArgumentException("Application ID cannot be null");
            }

            MaintStaffApplication existingApplication = maintStaffApplicationRepository.findByApplicationRefId(appRefId)
                    .orElseThrow(() -> new RuntimeException("Application not found"));

            if (application.getFirstName() != null) {
                existingApplication.setFirstName(application.getFirstName());
            }
            if (application.getLastName() != null) {
                existingApplication.setLastName(application.getLastName());
            }
            if (application.getMaintenanceBody() != null) {
                existingApplication.setMaintenanceBody(application.getMaintenanceBody());
            }
            if (application.getJobTitle() != null) {
                existingApplication.setJobTitle(application.getJobTitle());
            }
            if (application.getEmail() != null) {
                existingApplication.setEmail(application.getEmail());
            }
            if (application.getPhoneNum() != null) {
                existingApplication.setPhoneNum(application.getPhoneNum());
            }
            if (application.getApplicantRemarks() != null) {
                existingApplication.setApplicantRemarks(application.getApplicantRemarks());
            }

            existingApplication.setModifiedBy(((HashMap<String, String>) ThreadLocalUtil.get()).get("corpId"));
            existingApplication.setModifiedDtm(new Date());

            return maintStaffApplicationRepository.save(existingApplication);
        } catch (Exception e) {
            log.error("Error updating application", e);
            throw new Exception(e.getMessage());
        }
    }

    @Transactional
    public void delete(Integer appRefId) {
        try {
            if (appRefId == null) {
                throw new IllegalArgumentException("Application ID cannot be null");
            }

            MaintStaffApplication existingApplication = maintStaffApplicationRepository.findByApplicationRefId(appRefId)
                    .orElseThrow(() -> new RuntimeException("Application not found"));

            maintStaffApplicationRepository.deleteById(existingApplication.getId());
        } catch (Exception e) {
            log.error("Error deleting application", e);
            throw new RuntimeException(e.getMessage());
        }
    }

    public MaintStaffApplicationFilterResponse findAll(MaintStaffApplicationFilter filter) {
        // Set default values for pagination
        int pageNumber = (filter.getPageNumber() == null || filter.getPageNumber() <= 0) ? 1 : filter.getPageNumber();
        int pageSize = (filter.getPageSize() == null || filter.getPageSize() <= 0) ? Integer.MAX_VALUE : filter.getPageSize();

        // Set default values for sorting
        int orderBy = (filter.getOrderBy() == null) ? 0 : filter.getOrderBy();
        int orderType = (filter.getOrderType() == null) ? 0 : filter.getOrderType();

        // Validate orderBy and orderType
        if (filter.getOrderBy() == null ^ filter.getOrderType() == null) {
            throw new IllegalArgumentException("orderBy and orderType should either be both null or both non-null");
        }

        // Define sorting field
        String sortBy;
        switch (orderBy) {
            case 1:
                sortBy = "status";
                break;
            case 2:
                sortBy = "email";
                break;
            case 3:
                sortBy = "phoneNum";
                break;
            case 0:
            default:
                sortBy = "maintenanceBody";
                break;
        }

        // Define sorting direction
        Sort.Direction direction = (orderType == 1) ? Sort.Direction.DESC : Sort.Direction.ASC;

        // Create Pageable object
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, Sort.by(direction, sortBy));

        // Build the query with filters
        Page<MaintStaffApplication> page = maintStaffApplicationRepository.findAll((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.getMaintenance_body())) {
                predicates.add(criteriaBuilder.like(root.get("maintenanceBody"), filter.getMaintenance_body() + "%"));
            }
            if (StringUtils.hasText(filter.getStatus())) {
                predicates.add(criteriaBuilder.like(root.get("status"), filter.getStatus() + "%"));
            }
            if (StringUtils.hasText(filter.getEmail())) {
                predicates.add(criteriaBuilder.like(root.get("email"), filter.getEmail() + "%"));
            }
            if (filter.getPhone_num() != null) {
                predicates.add(criteriaBuilder.equal(root.get("phoneNum"), filter.getPhone_num()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        }, pageable);

        // Create response object
        MaintStaffApplicationFilterResponse response = new MaintStaffApplicationFilterResponse();
        response.setTotalRecords((int) page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setApplicationsList(page.getContent());

        return response;
    }

    public MaintStaffApplication findById(Integer appRefId) {
        try {
            return maintStaffApplicationRepository.findByApplicationRefId(appRefId)
                    .orElseThrow(() -> new RuntimeException("Application not found"));
        } catch (Exception e) {
            log.error("Error finding application by ID", e);
            throw new RuntimeException("Failed to find application by ID", e);
        }
    }

    @Transactional
    public MaintStaffApplication approve(Integer appRefId, String remarks) {
        if (appRefId == null) {
            throw new IllegalArgumentException("Application ID cannot be null");
        }

        return maintStaffApplicationRepository.findByApplicationRefId(appRefId)
                .map(existingApplication -> {
                    if (!"In Progress".equals(existingApplication.getStatus())) {
                        throw new IllegalStateException("Only applications with status 'In Progress' can be approved");
                    }
                    existingApplication.setStatus("Approved");
                    String corpId = ((HashMap<String, String>) ThreadLocalUtil.get()).get("corpId");
                    Date now = new Date();
                    existingApplication.setModifiedBy(corpId);
                    existingApplication.setModifiedDtm(now);
                    existingApplication.setApproverName(corpId);
                    existingApplication.setApproverRemarks(remarks);
                    existingApplication.setApprovedDtm(now);

                    MaintStaffPayload createPayload = new MaintStaffPayload();
                    createPayload.setStaffNum(existingApplication.getStaffNum());
                    createPayload.setFirstName(existingApplication.getFirstName());
                    createPayload.setLastName(existingApplication.getLastName());
                    createPayload.setMaintenanceBody(existingApplication.getMaintenanceBody());
                    createPayload.setJobTitle(existingApplication.getJobTitle());
                    createPayload.setEmail(existingApplication.getEmail());
                    createPayload.setPhoneNum(existingApplication.getPhoneNum());
                    createPayload.setStatus("Active");

                    try {
                        maintStaffService.createUser(createPayload);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }


                    return maintStaffApplicationRepository.save(existingApplication);
                })
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }


    @Transactional
    public MaintStaffApplication disapprove(Integer appRefId, String remarks) {
        if (appRefId == null) {
            throw new IllegalArgumentException("Application ID cannot be null");
        }

        return maintStaffApplicationRepository.findByApplicationRefId(appRefId)
                .map(existingApplication -> {
                    if (!"In Progress".equals(existingApplication.getStatus())) {
                        throw new IllegalStateException("Only applications with status 'In Progress' can be disapproved");
                    }
                    existingApplication.setStatus("Disapproved");
                    String corpId = ((HashMap<String, String>) ThreadLocalUtil.get()).get("corpId");
                    Date now = new Date();
                    existingApplication.setModifiedBy(corpId);
                    existingApplication.setModifiedDtm(now);
                    existingApplication.setApproverName(corpId);
                    existingApplication.setApproverRemarks(remarks);
                    existingApplication.setApprovedDtm(now);
                    return maintStaffApplicationRepository.save(existingApplication);
                })
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

}
