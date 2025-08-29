package ha.org.hk.memms.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import ha.org.hk.memms.EmailTemplate;
import ha.org.hk.memms.component.SmbServer;
import ha.org.hk.memms.enumdata.*;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.*;
import ha.org.hk.memms.pojo.vo.Attachment;
import ha.org.hk.memms.pojo.vo.ServiceEventStat;
import ha.org.hk.memms.pojo.vo.request.*;
import ha.org.hk.memms.pojo.vo.response.*;
import ha.org.hk.memms.repository.*;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.io.IOException;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static ha.org.hk.memms.enumdata.EamWorkOrderStatus.Released;
import static ha.org.hk.memms.enumdata.EquipmentStatus.*;
import static ha.org.hk.memms.enumdata.EmailType.*;
import static ha.org.hk.memms.enumdata.FollowUpActions.Put_WO_on_Hold;
import static ha.org.hk.memms.enumdata.SeStatus.*;
import static ha.org.hk.memms.enumdata.SeType.*;
import static ha.org.hk.memms.enumdata.ServiceStatus.CM_Complete;
import static ha.org.hk.memms.enumdata.ServiceStatus.PM_Complete;
import static ha.org.hk.memms.enumdata.WorkOrderStatus.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
@Slf4j
public class ServiceEventService {

    @Autowired
    private MaintStaffRepository maintStaffRepository;

    @Autowired
    private MaintenanceVisitFileRepository maintenanceVisitFileRepository;

    @Autowired
    private SmbServer smbService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ServiceEventRepository serviceEventRepository;

    @Autowired
    private EamWorkOrderRepository eamWorkOrderRepository;

    @Autowired
    private MemmsWorkOrderRepository memmsWorkOrderRepository;

    @Autowired
    private MemmsEquipmentRepository memmsEquipmentRepository;

    @Autowired
    private EamWorkOrderService  eamWorkOrderService;
    @Autowired
    private AuthService authService;

    @Autowired
    private EquipmentStatusLogRepository equipmentStatusLogRepository;

    @Autowired
    private ServiceEventFileRepository serviceEventFileRepository;

    @Autowired
    private EmailTemplateRepository emailTemplateRepository;

    @Autowired
    private MemmsWorkOrderApprovalLogRepository memmsWorkOrderApprovalLogRepository;

    @Autowired
    private Barcode1dRepository barcode1dRepository;


    @Value("${mail.sendEmail}")
    private boolean sendEmailConfig;

    @Value("${mail.emailDomain}")
    private String sendEmailDomain;

    @Value("${mail.systemReceiver}")
    private String sendEmailSystemReceiver;

    public void insertSeviceEventStat(List<WorkOrderInfo> source){
        List<Integer> workOrderNoList = source.stream().map(WorkOrderInfo::getWorkOrderNumber).collect(Collectors.toList());
        List<ServiceEventStat> serviceEventStatList = serviceEventRepository.getServiceEventStatByWorkOrderNumber(workOrderNoList);
        source.stream().forEach(
                workOrderInfo -> {
                    ServiceEventStat serviceEventStat = serviceEventStatList.stream().filter(sEStat ->
                                    sEStat.getWorkOrderNumber().equals(workOrderInfo.getWorkOrderNumber()))
                            .findFirst().orElse(null);
                    if (serviceEventStat != null) {
                        BeanUtils.copyProperties(serviceEventStat, workOrderInfo);
                    }
                }
        );
    }

    public void insertSeviceEventStat(WorkOrderInfo source){
        List<Integer> workOrderNoList = new ArrayList<>();
        workOrderNoList.add(source.getWorkOrderNumber());
        List<ServiceEventStat> serviceEventStatList = serviceEventRepository.getServiceEventStatByWorkOrderNumber(workOrderNoList);
        if(CollectionUtils.isEmpty(serviceEventStatList)){
            return;
        }
        serviceEventStatList.stream().filter(
                sEStat -> sEStat.getWorkOrderNumber().equals(source.getWorkOrderNumber())).findAny().ifPresent(serviceEventStat -> BeanUtils.copyProperties(serviceEventStat, source));
    }

    public void checkRoleAndStaffId(int workOrderNumber) throws GenericException {
        HashMap<String, Object> claims = ThreadLocalUtil.get();
        if(!claims.get("accessRole").equals("Internal"))
            if(!eamWorkOrderService.isStaffQualify((Integer) claims.get("staffId"), workOrderNumber)) {
                log.error("Staff not qualified to view service events for work order number: {}", workOrderNumber);
                throw new GenericException("Staff not qualified to view service events for work order number: " + workOrderNumber);
            }
    }

    public void deleteByWorkOrderNumber(int workOrderNumber) {
        List<ServiceEvent> serviceEvents = serviceEventRepository.findAllByWorkOrderNumber(workOrderNumber);
        serviceEventRepository.deleteAll(serviceEvents);
    }


    public ServiceEventGetAllResponse getAllSE(WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        ServiceEventGetAllResponse result = new ServiceEventGetAllResponse();
        checkRoleAndStaffId(workOrderNumberReq.getWorkOrderNumber());
        List<ServiceEvent> serviceEvents = serviceEventRepository.findAllByWorkOrderNumber(workOrderNumberReq.getWorkOrderNumber());
        List<ServiceEventRecord> serviceEventRecordList = new ArrayList<>();
        for (ServiceEvent i : serviceEvents) {
            serviceEventRecordList.add(convertToRecord(i));
        }
        result.setServiceEventRecords(serviceEventRecordList);
        result.setApprovalLogs(memmsWorkOrderApprovalLogRepository.findByWorkOrderNumberOrderByIdDesc(workOrderNumberReq.getWorkOrderNumber()));
        return result;
    }


    private ServiceEventRecord convertToRecord(ServiceEvent serviceEvent) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        String formattedDate = sdf.format(serviceEvent.getSeCheckInDatetime());

        ServiceEventRecord record = new ServiceEventRecord();
        record.setSeNum(serviceEvent.getSeNum());
        record.setSeStatus(SeStatus.getPositionByName(serviceEvent.getSeStatus()));
        record.setSeType(SeType.getPositionByName(serviceEvent.getSeType()));
        String serviceStatus = serviceEvent.getServiceStatus();
        if (serviceStatus == null) {
            record.setServiceStatus(null);
        } else {
            record.setServiceStatus(ServiceStatus.getPositionByName(serviceStatus));
        }
        if(serviceEvent.getMaintStaffId()!=null) {
            MaintStaff maintStaff = maintStaffRepository.findByStaffId(serviceEvent.getMaintStaffId());
            record.setEngineerName(maintStaff.getFirstName() +
                    " " + maintStaff.getLastName());
            record.setMaintenanceBody(maintStaff.getMaintenanceBody());
        }

        record.setMaintStaffName(serviceEvent.getMaintStaffName());
        record.setEngineerEmail(serviceEvent.getMaintStaffEmail());
        record.setEngineerPhone(serviceEvent.getMaintStaffPhone());
        record.setSeCheckInDateTime(serviceEvent.getSeCheckInDatetime());
        record.setSeEquipmentStatus(serviceEvent.getSeCurrentEquipmentStatus());
        record.setScheduledCollectedDate(serviceEvent.getScheduledCollectedDate());
        record.setSeCheckOutDateTime(serviceEvent.getSeCheckOutDatetime() == null ? null : serviceEvent.getSeCheckOutDatetime());
        record.setSeRemark(serviceEvent.getSeRemark());
        record.setFollowUpActions(FollowUpActions.getPositionByName(serviceEvent.getFollowUpActions()));
        record.setNextFollowUpDetails(NextFollowUpDetails.getPositionByName(serviceEvent.getNextFollowUpDetails()));
        record.setNextServiceDate(serviceEvent.getNextServiceExpectedCompleteDtm());
        record.setHaveFile(serviceEventFileRepository.countByVisitCode(String.valueOf(serviceEvent.getSeNum())) > 0);
        record.setLastSavedDtm(serviceEvent.getLastSavedDtm());
        record.setCheckOutBy(serviceEvent.getSeCheckOutConfirmedBy());
        record.setCanUpdate(serviceEvent.getCanUpdate());
        record.setRequestedTime(serviceEvent.getRequestedTime());
        record.setRequestedBy(serviceEvent.getRequestedBy());
        record.setCollectionTime(serviceEvent.getCollectionTime());
        record.setCollectionConfirmed(serviceEvent.getCollectionConfirmed());
        record.setAttendanceTime(serviceEvent.getAttendanceTime());
        record.setAttendedBy(serviceEvent.getAttendedBy());
        record.setReturnTime(serviceEvent.getReturnTime());
        record.setReturnConfirmed(serviceEvent.getReturnConfirmed());
        return record;
    }

    /**
     * Handles the check-in process for a service event.
     *
     * This method performs the following steps:
     * 1. Validates the asset number and work order number from the request to ensure they are valid integers.
     * 2. Checks if the work order exists in the `MemmsWorkOrder` repository:
     *    - If it exists, validates the asset number and updates the work order status to "Attended" if necessary.
     *    - If it does not exist, retrieves the work order from the `EamWorkOrder` repository, validates the asset number,
     *      and creates a new `MemmsWorkOrder` with the appropriate details.
     * 3. Creates a new `ServiceEvent` object, populates it with the provided details, and saves it to the database.
     * 4. Validates the file ID from the request:
     *    - If the file ID is null, throws an exception.
     *    - If the file ID is not zero, retrieves the associated file, updates its metadata, and saves it.
     * 5. Converts the created `ServiceEvent` to a `ServiceEventRecord` and returns it.
     *
     * @param workOrderCheckInRequest The request object containing details for the check-in process,
     *                                including asset number, work order number, service event type, and file ID.
     * @return A `ServiceEventRecord` object representing the newly created service event.
     * @throws GenericException If validation fails, such as invalid asset number, work order number, or file-related errors.
     */
    @Transactional(rollbackOn = Exception.class)
    public ServiceEventRecord checkIn(WorkOrderCheckInRequest workOrderCheckInRequest) throws GenericException {
        try{
            Integer.parseInt(workOrderCheckInRequest.getAssetNumber());
        }catch (NumberFormatException e){throw new GenericException("Asset Number Invalid");}

        try{
            Integer.parseInt(workOrderCheckInRequest.getWorkOrderNumber());
        }catch (NumberFormatException e){throw new GenericException("Work Order Number Invalid");}

        //Check if the asset is collected by someone
        if(workOrderCheckInRequest.getSeType() == 0 || workOrderCheckInRequest.getSeType() == 2){
            MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(Integer.parseInt(workOrderCheckInRequest.getAssetNumber()));
            if(memmsEquipment.getEquipmentCollectedBy()!= null && !memmsEquipment.getEquipmentCollectedBy().isEmpty()){
                throw new GenericException("Event Creation is disabled as the equipment has been collected by " + memmsEquipment.getEquipmentCollectedBy() + ".");
            }
        }

//        if(serviceEventRepository.countCheckedInServiceEventsByWorkOrderNumber(Integer.parseInt(workOrderCheckInRequest.getWorkOrderNumber()))>0){
//            throw new GenericException("Service event already checked in for work order number: " + workOrderCheckInRequest.getWorkOrderNumber());
//        }

        String name = null;
        if(((Map<String, String>) ThreadLocalUtil.get()).get("displayName")!=null){
            name = ((Map<String, String>) ThreadLocalUtil.get()).get("displayName");
        }else name = ((Map<String, String>) ThreadLocalUtil.get()).get("name");
        String oldWoSubStatus = null;

        log.info("User name from ThreadLocal: {}", name);
        Date currentDate = new Date();
        int timestamp = Math.abs((int) System.currentTimeMillis());
        log.info("Timestamp: {}", timestamp);

        // Check if work order exists in Memms
        MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(Integer.parseInt(workOrderCheckInRequest.getWorkOrderNumber()));
        MaintStaff maintStaff = null;
        if(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId")!=null) {
             maintStaff = maintStaffRepository.findByStaffId(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"));
        }
        EamWorkOrder eamWorkOrder = null;
        String workOrderStatusForInfo = null;

        if (memmsWorkOrder != null) {
            workOrderStatusForInfo = memmsWorkOrder.getWorkOrderStatus();
            oldWoSubStatus = memmsWorkOrder.getWorkOrderStatus();
            if (Integer.parseInt(workOrderCheckInRequest.getAssetNumber()) != memmsWorkOrder.getAssetNumber()) {
                throw new GenericException("The asset number does not match the record");
            }

            if(!memmsWorkOrder.getWorkOrderStatus().equals(Attended.getDisplayValue())&&
                    !(workOrderCheckInRequest.getSeType()==3||workOrderCheckInRequest.getSeType()==4) ){
                memmsWorkOrder.setWorkOrderStatus(Attended.getDisplayValue());
                memmsWorkOrderRepository.save(memmsWorkOrder);
            }

        } else {
            oldWoSubStatus = Unattended.getDisplayValue();
            workOrderStatusForInfo = Unattended.getDisplayValue();
            eamWorkOrder = eamWorkOrderRepository.findByWorkOrderNumber(Integer.parseInt(workOrderCheckInRequest.getWorkOrderNumber()));
            if (eamWorkOrder == null) {
                throw new GenericException("EamWorkOrder not found for work order number: " + workOrderCheckInRequest.getWorkOrderNumber());
            }
            if (Integer.parseInt(workOrderCheckInRequest.getAssetNumber()) != eamWorkOrder.getAssetNumber()) {
                throw new GenericException("The asset number does not match the record");
            }
            memmsWorkOrder = new MemmsWorkOrder();
            BeanUtils.copyProperties(eamWorkOrder, memmsWorkOrder);

            if(workOrderCheckInRequest.getSeType()==3||workOrderCheckInRequest.getSeType()==4){
                memmsWorkOrder.setWorkOrderStatus(workOrderStatusForInfo);
            }else memmsWorkOrder.setWorkOrderStatus(Attended.getDisplayValue());

            memmsWorkOrder.setWoSavedToEam("No");
            memmsWorkOrder.setWorkOrderCreationBy(name);
            memmsWorkOrder.setWorkOrderCreationDateTime(currentDate);
            memmsWorkOrder.setLastUpdatedBy(name);
            memmsWorkOrder.setLastUpdateDateTime(currentDate);
            memmsWorkOrder.setLastAttendedBy(name);
            if (maintStaff != null && !maintStaff.getStaffNum().isEmpty()) {
                memmsWorkOrder.setLastAttendedByStaffNum(maintStaff.getStaffNum());
            }
            memmsWorkOrderRepository.save(memmsWorkOrder);
        }

        // Create and save ServiceEvent
        ServiceEvent serviceEvent = new ServiceEvent();
        if(workOrderCheckInRequest.getSeType()==3||workOrderCheckInRequest.getSeType()==4){
            serviceEvent.setWoSubStatus(workOrderStatusForInfo);
        }
        //TODO
//        List<ServiceEvent> serviceEvents = serviceEventRepository
//                .findByWorkOrderNumberAndSeTypeNotInOrderByIdDesc(
//                        serviceEvent.getWorkOrderNumber(),
//                        Arrays.asList(SeType.HA_Info.getDisplayValue(), SeType.Supplementary.getDisplayValue())
//                );

        serviceEvent.setWoOldSubStatus(oldWoSubStatus);

        serviceEvent.setWorkOrderNumber(Integer.valueOf(workOrderCheckInRequest.getWorkOrderNumber()));
        serviceEvent.setSeNum(timestamp);
        serviceEvent.setSeType(SeType.getByPosition(workOrderCheckInRequest.getSeType()));
        serviceEvent.setMaintStaffName(name);
        if(((HashMap<String, String>) ThreadLocalUtil.get()).get("corpId")!=null)
        serviceEvent.setCorpId((String) ((Map<String, Object>) ThreadLocalUtil.get()).get("corpId"));
        if(maintStaff!=null) {
            serviceEvent.setMaintStaffId(maintStaff.getStaffId());
            serviceEvent.setMaintStaffEmail(maintStaff.getEmail());
            serviceEvent.setMaintStaffPhone(maintStaff.getPhoneNum());
        }
        serviceEvent.setSeCheckInDatetime(currentDate);
        serviceEvent.setSeStatus(Checked_In.getDisplayValue());
        serviceEvent.setCreatedBy(name);
        serviceEvent.setLastSavedDtm(new Date());
        serviceEvent.setCreatedDtm(currentDate);
        serviceEvent.setModifiedBy(name);
        serviceEvent.setModifiedDtm(currentDate);
        serviceEvent.setCanUpdate(true);
        serviceEventRepository.save(serviceEvent);

        if(workOrderCheckInRequest.getFileId()==null){
            log.error("File ID is null");
            throw new GenericException("File ID is null");
        }
        // Update associated files
        if (workOrderCheckInRequest.getFileId() != 0) { // If file id !=0
            ServiceEventFile file = maintenanceVisitFileRepository.findAllById(workOrderCheckInRequest.getFileId());
            if (file == null) {
                log.error("ServiceEventFile not found for id: {}", workOrderCheckInRequest.getFileId());
                throw new GenericException("Photo upload failed");
            }
            file.setVisitCode(String.valueOf(serviceEvent.getSeNum()));
            file.setModified_by(name);
            file.setModified_dtm(currentDate);
            maintenanceVisitFileRepository.save(file);
        }


        return convertToRecord(serviceEvent);
    }

    /**
     * Handles the check-in process for a workshop service event.
     *
     * This method performs the following steps:
     * 1. Validates the asset number and work order number from the request.
     * 2. Retrieves the `ServiceEvent` using the provided `seNum` and validates its existence.
     * 3. Ensures the work order number in the request matches the `ServiceEvent` record.
     * 4. Updates the `ServiceEvent` details, including status, timestamps, and staff information.
     * 5. Updates the associated `MemmsWorkOrder` with the latest attendance details.
     * 6. Validates the file ID from the request and updates the associated file metadata if applicable.
     * 7. Converts the updated `ServiceEvent` to a `ServiceEventRecord` and returns it.
     *
     * @param workOrderCheckInRequest The request object containing details for the check-in process,
     *                                including asset number, work order number, and file ID.
     * @return A `ServiceEventRecord` object representing the updated service event.
     * @throws GenericException If validation fails, such as invalid asset number, work order number,
     *                          missing `ServiceEvent`, or file-related errors.
     */
    @Transactional(rollbackOn = Exception.class)
    public ServiceEventRecord checkInWorkshopWorkOrder(WorkOrderCheckInRequest workOrderCheckInRequest) throws GenericException {
        try {
            Integer.parseInt(workOrderCheckInRequest.getAssetNumber());
        } catch (NumberFormatException e) {
            throw new GenericException("Asset Number Invalid");
        }

        try {
            Integer.parseInt(workOrderCheckInRequest.getWorkOrderNumber());
        } catch (NumberFormatException e) {
            throw new GenericException("Work Order Number Invalid");
        }

        // Extract the ServiceEvent using seNum from the request
        ServiceEvent serviceEvent = serviceEventRepository.findBySeNum(workOrderCheckInRequest.getSeNum());
        if (serviceEvent == null) {
            throw new GenericException("ServiceEvent not found for seNum: " + workOrderCheckInRequest.getSeNum());
        }

        // Validate the work order and asset number
        if (!serviceEvent.getWorkOrderNumber().equals(Integer.parseInt(workOrderCheckInRequest.getWorkOrderNumber()))) {
            throw new GenericException("Work order number does not match the ServiceEvent record");
        }

        String name = ((Map<String, String>) ThreadLocalUtil.get()).get("name");
        log.info("User name from ThreadLocal: {}", name);
        Date currentDate = new Date();

        // Update the ServiceEvent details
        serviceEvent.setMaintStaffName(name);
        serviceEvent.setSeCheckInDatetime(currentDate);
        serviceEvent.setSeStatus(In_Progress.getDisplayValue());
        serviceEvent.setAttendanceTime(currentDate);
        serviceEvent.setAttendedBy(name);
        serviceEvent.setModifiedBy(name);
        serviceEvent.setModifiedDtm(currentDate);
        serviceEvent.setLastSavedDtm(new Date());
        serviceEvent.setCanUpdate(true);
        serviceEventRepository.save(serviceEvent);

        MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber());
        MaintStaff maintStaff = maintStaffRepository.findByStaffId(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"));
        memmsWorkOrder.setLastAttendedBy(name);
        memmsWorkOrder.setWorkOrderStatus(Attended.getDisplayValue());
        memmsWorkOrder.setLastAttendedByStaffNum(maintStaff.getStaffNum());
        memmsWorkOrder.setLastUpdateDateTime(currentDate);
        memmsWorkOrder.setLastUpdatedBy(name);


        if (workOrderCheckInRequest.getFileId() == null) {
            log.error("File ID is null");
            throw new GenericException("File ID is null");
        }

        // Update associated files
        if (workOrderCheckInRequest.getFileId() != 0) { // If file id != 0
            ServiceEventFile file = maintenanceVisitFileRepository.findAllById(workOrderCheckInRequest.getFileId());
            if (file == null) {
                log.error("ServiceEventFile not found for id: {}", workOrderCheckInRequest.getFileId());
                throw new GenericException("Photo upload failed");
            }
            file.setVisitCode(String.valueOf(serviceEvent.getSeNum()));
            file.setModified_by(name);
            file.setModified_dtm(currentDate);
            maintenanceVisitFileRepository.save(file);
        }

        return convertToRecord(serviceEvent);
    }

    @Transactional(rollbackOn = Exception.class)
    public List<ServiceEventRecord> batchCheckIn(List<WorkOrderCheckInRequest> workOrderCheckInRequestList) throws GenericException {
        List<ServiceEventRecord> serviceEventRecordList = new ArrayList<>();
        for (WorkOrderCheckInRequest i : workOrderCheckInRequestList) {
            serviceEventRecordList.add(checkIn(i));
        }
        return serviceEventRecordList;
    }

    public ServiceEventConfirm submitServiceEventForm(ServiceEventSubmitReq submitReq) throws GenericException, MessagingException, JsonProcessingException {
        String name = null;
        if(((Map<String, String>) ThreadLocalUtil.get()).get("displayName")!=null){
            name = ((Map<String, String>) ThreadLocalUtil.get()).get("displayName");}
        else name = ((Map<String, String>) ThreadLocalUtil.get()).get("name");

        Date currentDate = new Date();

        // Retrieve the ServiceEvent
        ServiceEvent serviceEvent = serviceEventRepository.findBySeNum(submitReq.getSeNum());
        MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber());
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(memmsWorkOrder.getAssetNumber());
        if(serviceEvent.getSeType().equals(Supplementary.getDisplayValue()) || serviceEvent.getSeType().equals(HA_Info.getDisplayValue())){
            memmsWorkOrder.setWorkOrderStatus(serviceEvent.getWoSubStatus());
        }

        if (serviceEvent == null) {
            log.error("ServiceEvent not found for seNum: {}", submitReq.getSeNum());
            throw new GenericException("ServiceEvent not found for seNum: " + submitReq.getSeNum());
        }else if(serviceEvent.getSeStatus().equals(Checked_Out.getDisplayValue())){
            log.error("Service event already checked out for seNum: {}", submitReq.getSeNum());
            throw new GenericException("Service event already checked out for seNum: " + submitReq.getSeNum() + ". Please refresh the page.");
        }

        if(!serviceEvent.getSeType().equals(Workshop.getDisplayValue())) {
            if (((Map<String, String>) ThreadLocalUtil.get()).get("corpId") != null && serviceEvent.getCorpId() != null) {
                if (!Objects.equals(((Map<String, String>) ThreadLocalUtil.get()).get("corpId"), serviceEvent.getCorpId())) {
                    throw new GenericException("Staff not qualified to submit service events form for Service Event: " + serviceEvent.getSeNum());
                }
            } else {
                if (!Objects.equals(((Map<String, Integer>) ThreadLocalUtil.get()).get("staffId"), serviceEvent.getMaintStaffId())) {
                    throw new GenericException("Staff not qualified to submit service events form for Service Event: " + serviceEvent.getSeNum());
                }
            }
        }

        if (submitReq.getFollowUpActions() == null) {
            serviceEvent.setFollowUpActions(null);
        } else {
            serviceEvent.setFollowUpActions(FollowUpActions.getByPosition(submitReq.getFollowUpActions()));
        }

        // Update ServiceEvent details
        if(submitReq.getServiceStatus()!=null) {
            if (eamWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber()).getWorkOrderType().equals("Preventive")) {
                if (submitReq.getServiceStatus() < 2) {
                    throw new GenericException("Invalid Service Status");
                }
            } else if (eamWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber()).getWorkOrderType().equals("Corrective")) {
                if (submitReq.getServiceStatus() > 2) {
                    throw new GenericException("Invalid Service Status");
                }
            }

            serviceEvent.setServiceStatus(ServiceStatus.getByPosition(submitReq.getServiceStatus()));

            Map<String, String> statusMap = getStatusMap(serviceEvent,
                    memmsEquipmentRepository.findByAssetNumber(memmsWorkOrder.getAssetNumber()),
                    null);
            serviceEvent.setWoNewSubStatus(statusMap.get("woStatus"));

        }else {
            serviceEvent.setServiceStatus(null);
        }

        if(serviceEvent.getSeType().equals(Remote.getDisplayValue()) && submitReq.getCanUpdate()==false){
            serviceEvent.setSeStatus(Pending_Checkout.getDisplayValue());
        }


        if (submitReq.getNextFollowUpDetails() != null && submitReq.getSeRemark() == null && submitReq.getNextFollowUpDetails() == 2) {
            log.error("Remark is null while Next Follow Up Details is Others (State in remarks)");
            throw new GenericException("Remark is null while Next Follow Up Details is Others (State in remarks)");
        }else serviceEvent.setSeRemark(submitReq.getSeRemark());

        serviceEvent.setQuotation_acknowledgment(submitReq.getQuotationAcknowledgement());
        serviceEvent.setCondemnation_acknowledgment(submitReq.getCondemnationAcknowledgement());
        serviceEvent.setNextFollowUpDetails(NextFollowUpDetails.getByPosition(submitReq.getNextFollowUpDetails()));
        serviceEvent.setNextServiceExpectedCompleteDtm(submitReq.getNextServiceDate());
        serviceEvent.setModifiedBy(name);
        serviceEvent.setModifiedDtm(currentDate);
        serviceEvent.setWoSubStatus(memmsWorkOrder.getWorkOrderStatus());
        if(serviceEvent.getSeType().equals(Supplementary.getDisplayValue())|| serviceEvent.getSeType().equals(HA_Info.getDisplayValue())){
            serviceEvent.setSeStatus(Checked_Out.getDisplayValue());
        }
        if(submitReq.getCanUpdate() == null){
            submitReq.setCanUpdate(true);
        }
        serviceEvent.setCanUpdate(submitReq.getCanUpdate());

        if(submitReq.getSeEquipmentStatus() != null && !serviceEvent.getSeType().equals(Workshop.getDisplayValue())) {
            String originalEquipmentStatus = memmsEquipment.getEquipmentStatus();
            EquipmentStatusLog equipmentStatusLog = new EquipmentStatusLog();

            //if(equipmentStatusLogRepository.findBySeNum(serviceEvent.getSeNum())==null){
            equipmentStatusLog.setAssetNumber(memmsEquipment.getAssetNumber());
            equipmentStatusLog.setEquipmentStatusOld(memmsEquipment.getEquipmentStatus());
            equipmentStatusLog.setWorkOrderNumber(serviceEvent.getWorkOrderNumber());
            equipmentStatusLog.setSeNum(serviceEvent.getSeNum());
            equipmentStatusLog.setCreatedBy(name);
            equipmentStatusLog.setCreatedDtm(currentDate);
            //}else equipmentStatusLog = equipmentStatusLogRepository.findBySeNum(serviceEvent.getSeNum());

            if (submitReq.getSeEquipmentStatus().equals(Out_Of_Service.getDisplayValue())) {
                memmsEquipment.setEquipmentStatus(Out_Of_Service.getDisplayValue());
            } else if (submitReq.getSeEquipmentStatus().equals(Ready_For_Use.getDisplayValue())) {
                if (!memmsEquipment.getEquipmentStatus().equals(Ready_For_Use.getDisplayValue())) {
                    memmsEquipment.setEquipmentStatus(Pending_Functional_Check.getDisplayValue());
                }
            }

//            if ((!originalEquipmentStatus.equals(Out_Of_Service.getDisplayValue()) &&
//                    memmsEquipment.getEquipmentStatus().equals(Out_Of_Service.getDisplayValue()))) {
//                try {
//                    sendNotifyEmail(serviceEvent, memmsEquipment, memmsWorkOrder, EmailType.DEFAULT, null);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }

            if ((serviceEvent.getSeType().equals(Remote.getDisplayValue())&&submitReq.getCanUpdate()==false)) {
                try {
                    sendNotifyEmail(serviceEvent, memmsEquipment, memmsWorkOrder, REMOTE, null);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if(!serviceEvent.getSeType().equals(Workshop.getDisplayValue())) {
                serviceEvent.setSeOldEquipmentStatus(originalEquipmentStatus);
                serviceEvent.setSeCurrentEquipmentStatus(submitReq.getSeEquipmentStatus());
            }
            //Equipment Status Log
            equipmentStatusLog.setEquipmentStatusOld(originalEquipmentStatus);
            equipmentStatusLog.setEquipmentStatusNew(memmsEquipment.getEquipmentStatus());
            memmsEquipmentRepository.save(memmsEquipment);
            equipmentStatusLogRepository.save(equipmentStatusLog);
        }

        serviceEvent.setLastSavedDtm(currentDate);
        if(serviceEvent.getSeType().equals(Supplementary.getDisplayValue())|| serviceEvent.getSeType().equals(HA_Info.getDisplayValue())){ serviceEvent.setCanUpdate(false);}
        memmsWorkOrder.setLastAttendedBy(name);
        if (((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId") != null) {
            MaintStaff maintStaff = maintStaffRepository.findByStaffId(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"));
            memmsWorkOrder.setLastAttendedByStaffNum(maintStaff.getStaffNum());
        }

        if(submitReq.getInfoType()!=null){
            serviceEvent.setInfoType(InfoType.getByPosition(submitReq.getInfoType()));
        }

        serviceEventRepository.save(serviceEvent);
        memmsWorkOrderRepository.save(memmsWorkOrder);

        // Update associated files
        for (int fileId : submitReq.getFileId()) {
            ServiceEventFile file = maintenanceVisitFileRepository.findAllById(fileId);
            if (file == null) {
                log.error("ServiceEventFile not found for id: {}", fileId);
                throw new GenericException("ServiceEventFile not found for id: " + fileId);
            }
            file.setVisitCode(String.valueOf(submitReq.getSeNum()));
            file.setModified_by(name);
            file.setModified_dtm(currentDate);
            maintenanceVisitFileRepository.save(file);
        }

        // Prepare and return confirmation
        ServiceEventConfirm confirm = new ServiceEventConfirm();
        confirm.setSeNum((long) submitReq.getSeNum());
        confirm.setSeStatus(SeStatus.getPositionByName(serviceEvent.getSeStatus()));
        return confirm;
    }

    private void sendNotifyEmail(ServiceEvent serviceEvent, MemmsEquipment memmsEquipment, MemmsWorkOrder memmsWorkOrder, EmailType emailType, performCheckingRequest performCheckingRequest) throws MessagingException, GenericException, JsonProcessingException {
        EmailTemplate template;
        switch (emailType) {
            case PERFORM_CHECKING:
                template = emailTemplateRepository.findById(5).orElse(null);
                break;
            case REMOTE:
                template = emailTemplateRepository.findById(7).orElse(null);
                break;
            case FAILED:
            case DEFAULT:
            case HA_CONTACT:
            default:
                template = emailTemplateRepository.findById(4).orElse(null);
                break;
        }
        String title = (serviceEvent != null)
                ? serviceEvent.getServiceStatus() + " - WO#" + serviceEvent.getWorkOrderNumber() + " - Asset " + memmsEquipment.getAssetNumber()
                : "WO#" + memmsWorkOrder.getWorkOrderNumber() + " - Asset " + memmsEquipment.getAssetNumber();

        if(emailType == REMOTE){
            title = "Remote Service Pending Checkout Notification";
        }

        emailConstructor(serviceEvent, memmsEquipment, memmsWorkOrder, template, title, emailType, performCheckingRequest);
    }

    private void emailConstructor(ServiceEvent serviceEvent, MemmsEquipment memmsEquipment, MemmsWorkOrder memmsWorkOrder, EmailTemplate emailTemplate, String title, EmailType emailType, performCheckingRequest performCheckingRequest) throws GenericException, MessagingException, JsonProcessingException {
        if (emailTemplate == null) return;

        String emailBody = emailTemplate.getEmailBody();
        String formattedBody = emailBody
                .replace("{WONumber}", String.valueOf(memmsWorkOrder.getWorkOrderNumber()))
                .replace("{AssetNumber}", memmsEquipment != null && memmsEquipment.getAssetNumber() != null ? checkString(memmsEquipment.getAssetNumber().toString()) : "")
                .replace("{Hospital}", checkString(memmsEquipment.getHospitalCode()))
                .replace("{LocationCode}", checkString(memmsEquipment.getLocationCode()))
                .replace("{AssetDescription}", checkString(memmsEquipment.getAssetDescription()))
                .replace("{Manufacturer}", checkString(memmsEquipment.getManufacturer()))
                .replace("{Brand}", checkString(memmsEquipment.getBrand()))
                .replace("{Model}", checkString(memmsEquipment.getModel()))
                .replace("{SerialNumber}", checkString(memmsEquipment.getSerialNumber()))
                .replace("{MaintenanceBody}", memmsWorkOrder.getMaintenanceBody())
                .replace("{SECheckInTime}",
                        serviceEvent != null && serviceEvent.getSeCheckInDatetime() != null
                                ? checkString(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(serviceEvent.getSeCheckInDatetime()))
                                : "")
                .replace("{SECheckInBy}", serviceEvent != null ? checkString(serviceEvent.getMaintStaffName()) : "")
                .replace("{SECheckOutTime}",
                        serviceEvent != null && serviceEvent.getSeCheckOutDatetime() != null
                                ? checkString(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(serviceEvent.getSeCheckOutDatetime()))
                                : "")
                .replace("{SECheckOutBy}", serviceEvent != null ? checkString(serviceEvent.getSeCheckOutConfirmedBy()) : "")
                .replace("{SECheckOutStaffEmail}", serviceEvent != null ? checkString(serviceEvent.getSeCheckOutConfirmedByEmail()) : "")
                .replace("{FollowUpActions}", serviceEvent != null ? checkString(serviceEvent.getFollowUpActions()) : "")
                .replace("{Remarks}", serviceEvent != null ? checkString(serviceEvent.getSeRemark()) : "")
                .replace("{VendorEmail}", serviceEvent != null ? checkString(maintStaffRepository.findById(serviceEvent.getMaintStaffId()).orElse(new MaintStaff()).getEmail()) : "")
                .replace("{Cluster}", checkString(memmsEquipment.getClusterCode()))
                .replace("{AssetOwner}", checkString(memmsEquipment.getAssetOwner()));

        if(emailType==HA_CONTACT){
             formattedBody = formattedBody.replace("{EquipmentStatus}", checkString(serviceEvent.getSeCurrentEquipmentStatus()));
        }else {
            formattedBody = formattedBody.replace("{EquipmentStatus}", checkString(memmsEquipment.getEquipmentStatus()));
        }

        if (emailType == EmailType.PERFORM_CHECKING && performCheckingRequest != null) {
            List<Integer> activeWO = getActiveWorkOrderNumbersByAssetNumber(memmsEquipment.getAssetNumber());
            ObjectMapper objectMapper = new ObjectMapper();
            String affectedWOJson = objectMapper.writeValueAsString(activeWO.stream().map(String::valueOf).collect(Collectors.toList()));
            String displayName = ((Map<String, String>) ThreadLocalUtil.get()).get("displayName") != null ? ((Map<String, String>) ThreadLocalUtil.get()).get("displayName") : "";
            String email = ((Map<String, String>) ThreadLocalUtil.get()).get("email") != null ? ((Map<String, String>) ThreadLocalUtil.get()).get("email") : "";
            String alertReason = "";
            if (performCheckingRequest.getInputStatus() != null) {
                switch (performCheckingRequest.getInputStatus()) {
                    case 0: alertReason = "Functional Check Pass"; break;
                    case 1: alertReason = "Functional Check Failed"; break;
                    case 2: alertReason = "Functional Check Deferred"; break;
                    default: alertReason = "";
                }
            }
            formattedBody = formattedBody
                    .replace("{FunctionalCheckPerformedBy}", displayName)
                    .replace("{FunctionalCheckPerformedByEmail}", email)
                    .replace("{AffectedWO}", affectedWOJson)
                    .replace("{AlertReason}", alertReason);

            formattedBody = formattedBody.replace("{MaintenanceBodyContactEmail}",
                            memmsEquipment.getMaintContractEmail() != null ? memmsEquipment.getMaintContractEmail(): "")
                    .replace("{FunctionalCheckPerformedOn}",
                            checkString(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())));
        } else {
            formattedBody = formattedBody.replace("{AlertReason}", serviceEvent != null ? checkString(serviceEvent.getServiceStatus()) : "");
        }

        if(emailType != PERFORM_CHECKING) {
            formattedBody = formattedBody
                    .replace("{WORequesterEmail}", checkString(memmsWorkOrder.getHaContactEmail()));
        }

        // Send emails based on type
        if(emailType == PERFORM_CHECKING){
            emailService.sendEmail(sendEmailDomain, sendEmailDomain, title, formattedBody, sendEmailConfig);
        } else emailService.sendEmail(sendEmailDomain, sendEmailSystemReceiver, title, formattedBody, sendEmailConfig);

//        if (emailType == EmailType.FAILED) {
//            emailService.sendEmail(sendEmailDomain, sendEmailDomain, title, formattedBody, sendEmailConfig);
//        }

        if (emailType == EmailType.HA_CONTACT) {
            String email = memmsWorkOrder.getHaContactEmail();
            emailService.sendEmail(sendEmailDomain, email, title, formattedBody, sendEmailConfig);
        }

        if (emailType == REMOTE) {
            emailService.sendEmail(sendEmailDomain, memmsWorkOrder.getHaContactEmail(), title, formattedBody, sendEmailConfig);
        }
    }

    public static String checkString(String str) {
        return Optional.ofNullable(str).filter(s -> !s.isEmpty()).orElse("");
    }


    public List<ServiceEventCheckoutList> checkoutList(ServiceEventCheckoutListReq checkoutListReq) {
        List<String> statuses = Arrays.asList(Checked_In.getDisplayValue(), Pending_Checkout.getDisplayValue());
        return serviceEventRepository.checkOutList(
                checkoutListReq.getMaintenanceBody(),
                ((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"),
                statuses
        );
    }

    public ServiceEventCheckout checkOutConfirm(ServiceEventCheckoutConfirm serviceEventCheckoutConfirm) throws GenericException {
        MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(serviceEventCheckoutConfirm.getWorkOrderNumber());
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(memmsWorkOrder.getAssetNumber());
        //EquipmentStatusLog equipmentStatusLog = equipmentStatusLogRepository.findBySeNum(serviceEventCheckoutConfirm.getSeNum());
        ServiceEvent serviceEvent = serviceEventRepository.findBySeNum(serviceEventCheckoutConfirm.getSeNum());
        String originalEquipmentStatus = memmsEquipment.getEquipmentStatus();

        if (serviceEvent == null) {
            throw new GenericException("ServiceEvent not found for seNum: " + serviceEventCheckoutConfirm.getSeNum());
        }else if(serviceEvent.getSeStatus().equals(Checked_Out.getDisplayValue())){
            log.error("Service event already checked out for seNum: {}", serviceEvent.getSeNum());
            throw new GenericException("Service event already checked out for seNum: " + serviceEvent.getSeNum() + ". Please refresh the page.");
        }

        ///if(equipmentStatusLog==null) {
        EquipmentStatusLog equipmentStatusLog = new EquipmentStatusLog();
        equipmentStatusLog.setWorkOrderNumber(memmsWorkOrder.getWorkOrderNumber());
        equipmentStatusLog.setSeNum(serviceEventCheckoutConfirm.getSeNum());
        equipmentStatusLog.setAssetNumber(memmsWorkOrder.getAssetNumber());
        equipmentStatusLog.setEquipmentStatusOld(memmsEquipment.getEquipmentStatus());
        equipmentStatusLog.setCreatedBy(((Map<String, String>) ThreadLocalUtil.get()).get("displayName"));
        equipmentStatusLog.setCreatedDtm(new Date());
        //}

        String name = ((Map<String, String>) ThreadLocalUtil.get()).get("displayName");
        String email = ((Map<String, String>) ThreadLocalUtil.get()).get("email");
        Date currentDate = new Date();

        Map<String, String> statusMap = getStatusMap(serviceEvent, memmsEquipment, serviceEventCheckoutConfirm.getInputStatusRemark());

        String workOrderStatus = statusMap.get("woStatus");

        updateStatuses(serviceEvent, memmsWorkOrder, memmsEquipment,
                statusMap.get("seStatus"), workOrderStatus,
                statusMap.get("eqStatus"), equipmentStatusLog);

        // Update common fields
        serviceEvent.setSeCheckOutDatetime(currentDate);
        serviceEvent.setSeCheckOutConfirmedBy(name);
        serviceEvent.setCanUpdate(false);
        serviceEvent.setSeCheckOutConfirmedByEmail(email);
//        serviceEvent.setSeNewEquipmentStatus(statusMap.get("eqStatus"));
//        serviceEvent.setWoNewSubStatus(statusMap.get("woStatus"));
        serviceEvent.setModifiedBy(name);
        serviceEvent.setModifiedDtm(currentDate);
        memmsWorkOrder.setLastUpdatedBy(name);
        memmsWorkOrder.setLastUpdateDateTime(currentDate);

        // Save entities
        serviceEventRepository.save(serviceEvent);
        memmsWorkOrderRepository.save(memmsWorkOrder);
        memmsEquipmentRepository.save(memmsEquipment);

        //Send Email
        try {
            serviceEvent.setSeCurrentEquipmentStatus(originalEquipmentStatus);
            sendNotifyEmail(serviceEvent, memmsEquipment, memmsWorkOrder, EmailType.HA_CONTACT, null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if(serviceEventCheckoutConfirm.getInputStatusRemark()!=null && !serviceEventCheckoutConfirm.getInputStatusRemark().isEmpty()) {
            performCheckingRequest performCheckingRequest = new performCheckingRequest();
            performCheckingRequest.setInputStatus(Integer.valueOf(serviceEventCheckoutConfirm.getInputStatusRemark()));
            //Send Email
            try {
                sendNotifyEmail(serviceEvent, memmsEquipment, memmsWorkOrder, PERFORM_CHECKING, performCheckingRequest);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Prepare and return response
        ServiceEventCheckout serviceEventCheckout = new ServiceEventCheckout();
        ServiceEventConfirm confirm = new ServiceEventConfirm();
        confirm.setSeStatus(SeStatus.getPositionByName(serviceEvent.getSeStatus()));
        serviceEventCheckout.getServiceEventConfirmList().add(confirm);
        return serviceEventCheckout;
    }

    public peformCheckoutResponse performChecking(performCheckingRequest performCheckingRequest){

        boolean isFailed = false;
        MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(performCheckingRequest.getWorkOrderNumber());
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(performCheckingRequest.getAssetNumber());
        EquipmentStatusLog equipmentStatusLog = new EquipmentStatusLog();
        equipmentStatusLog.setWorkOrderNumber(memmsWorkOrder.getWorkOrderNumber());
        equipmentStatusLog.setSeNum(performCheckingRequest.getSeNum());
        equipmentStatusLog.setAssetNumber(memmsWorkOrder.getAssetNumber());
        equipmentStatusLog.setEquipmentStatusOld(memmsEquipment.getEquipmentStatus());
        equipmentStatusLog.setCreatedBy(((Map<String, String>) ThreadLocalUtil.get()).get("name"));
        equipmentStatusLog.setCreatedDtm(new Date());

        String equipmentStatus = EquipmentStatus.getByPosition(performCheckingRequest.getInputStatus());

        if(memmsWorkOrder.getWorkOrderStatus().equals(Pending_Submit.getDisplayValue()) && performCheckingRequest.getInputStatus()==1){
            updateStatuses(null, memmsWorkOrder, memmsEquipment, null, Attended.getDisplayValue(), equipmentStatus, equipmentStatusLog);
        }else updateStatuses(null, null, memmsEquipment, null, null, equipmentStatus, equipmentStatusLog);

        if(performCheckingRequest.getInputStatus()==1){
            //Send Email Boolean
            isFailed = true;
        }

        try {
//            if(isFailed){
//                sendNotifyEmail(null, memmsEquipment, memmsWorkOrder, EmailType.FAILED, null);
//            }
            sendNotifyEmail(null, memmsEquipment, memmsWorkOrder, EmailType.PERFORM_CHECKING, performCheckingRequest);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Prepare and return response
        peformCheckoutResponse peformCheckoutResponse = new peformCheckoutResponse();
        peformCheckoutResponse.setAssetNumber(memmsEquipment.getAssetNumber());
        peformCheckoutResponse.setEquipmentStatus(memmsEquipment.getEquipmentStatus());
        return peformCheckoutResponse;
    }


    public Map<String, String> getStatusMap(ServiceEvent serviceEvent, MemmsEquipment memmsEquipment, String inputStatusRemark) {
        Map<String, String> statusMap = new HashMap<>();
        if(!Objects.equals(serviceEvent.getSeType(), Workshop.getDisplayValue())) {
            statusMap.put("seStatus", Checked_Out.getDisplayValue());
        } else statusMap.put("seStatus", serviceEvent.getSeStatus());


        ServiceStatus status = Arrays.stream(ServiceStatus.values())
                .filter(e -> e.getDisplayValue().equals(serviceEvent.getServiceStatus()))
                .findAny()
                .orElseThrow(() -> new IllegalArgumentException("Invalid service status"));

        updateWoStatus(status, serviceEvent, statusMap);
        updateEqStatus(status, memmsEquipment, inputStatusRemark, statusMap);

        return statusMap;
    }

    private void updateWoStatus(ServiceStatus status, ServiceEvent serviceEvent, Map<String, String> statusMap) {
        switch (status) {
            case PM_Complete:
            case CM_Complete:
                statusMap.put("woStatus", Pending_Submit.getDisplayValue());
                break;
            case CM_Pending_Completion:
            case PM_Pending_Completion:
                if (Put_WO_on_Hold.getDisplayValue().equals(serviceEvent.getFollowUpActions())) {
                    statusMap.put("woStatus", On_Hold.getDisplayValue());
                } else {
                    statusMap.put("woStatus", Attended.getDisplayValue());
                }
                break;
            case PM_Failed:
                statusMap.put("woStatus", On_Hold.getDisplayValue());
                break;
        }
    }

    private void updateEqStatus(ServiceStatus status, MemmsEquipment memmsEquipment, String inputStatusRemark, Map<String, String> statusMap) {
        String oldEquipmentStatus = memmsEquipment.getEquipmentStatus();
        switch (status) {
            case PM_Complete:
            case CM_Complete:
                if (!StringUtils.hasLength(inputStatusRemark)) {
                    statusMap.put("eqStatus", oldEquipmentStatus);
                } else {
                    switch (inputStatusRemark) {
                        case "0":
                            if (Out_Of_Service.getDisplayValue().equals(oldEquipmentStatus)) {
                                statusMap.put("eqStatus", Pending_Functional_Check.getDisplayValue());
                            } else {
                                statusMap.put("eqStatus", Ready_For_Use.getDisplayValue());
                            }
                            break;
                        case "1":
                            statusMap.put("eqStatus", Out_Of_Service.getDisplayValue());
                            break;
                        case "2":
                            statusMap.put("eqStatus", Pending_Functional_Check.getDisplayValue());
                            break;
                        default:
                            statusMap.put("eqStatus", oldEquipmentStatus);
                            break;
                    }
                }
                break;
            case CM_Pending_Completion:
            case PM_Pending_Completion:
                if (inputStatusRemark != null) {
                    switch (inputStatusRemark) {
                        case "0":
                            statusMap.put("eqStatus", Ready_For_Use.getDisplayValue());
                            break;
                        case "1":
                            statusMap.put("eqStatus", Out_Of_Service.getDisplayValue());
                            break;
                        case "2":
                            statusMap.put("eqStatus", Pending_Functional_Check.getDisplayValue());
                            break;
                        default:
                            statusMap.put("eqStatus", oldEquipmentStatus);
                            break;
                    }
                }
                break;
            case PM_Failed:
                statusMap.put("eqStatus", Out_Of_Service.getDisplayValue());
                break;
        }
    }

    private void updateStatuses(ServiceEvent serviceEvent, MemmsWorkOrder memmsWorkOrder, MemmsEquipment memmsEquipment,
                                String seStatus, String woStatus, String eqStatus, EquipmentStatusLog equipmentStatusLog) {
        if (seStatus != null) {
            serviceEvent.setSeStatus(seStatus);
            serviceEventRepository.save(serviceEvent);
        }
        if (woStatus != null) {
            memmsWorkOrder.setWorkOrderStatus(woStatus);
            memmsWorkOrderRepository.save(memmsWorkOrder);
        }
        if (eqStatus != null) {
            memmsEquipment.setEquipmentStatus(eqStatus);
            equipmentStatusLog.setEquipmentStatusNew(eqStatus);
            equipmentStatusLogRepository.save(equipmentStatusLog);
            memmsEquipmentRepository.save(memmsEquipment);
        }
    }


    public BatchCheckInInformationResponse batchCheckInInformation(Integer assetNumber) throws GenericException {
        String memmsUnattendedStatus = Unattended.getDisplayValue();
        String eamReleasedStatus = Released.getDisplayValue();
        String onHoldStatus = On_Hold.getDisplayValue();
        String attendedStatus = Attended.getDisplayValue();
        String workOrderType = "Preventive";

        if(serviceEventRepository.countCheckedInServiceEventsByAssetNumber(assetNumber, Checked_In.getDisplayValue())>0){
            throw new GenericException("Service event already checked in for asset number: " + assetNumber);
        }

        Optional<MemmsWorkOrder> memmsWorkOrderOpt = memmsWorkOrderRepository.findFirstByAssetNumberAndStatusAndType(assetNumber, memmsUnattendedStatus, onHoldStatus, attendedStatus, workOrderType);
        if (memmsWorkOrderOpt.isPresent()) {
            MemmsWorkOrder memmsWorkOrder = memmsWorkOrderOpt.get();
            if (eamWorkOrderService.isStaffQualify(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"), memmsWorkOrder.getWorkOrderNumber())) {
                return createBatchCheckInInformationResponse(memmsWorkOrder);
            }else throw new GenericException("Staff not qualified to view service events for work order number: " + memmsWorkOrder.getWorkOrderNumber());
        }

        Optional<EamWorkOrder> eamWorkOrderOpt = eamWorkOrderRepository.findFirstByAssetNumberAndStatusAndType(assetNumber, eamReleasedStatus, onHoldStatus, attendedStatus, workOrderType);
        if (eamWorkOrderOpt.isPresent()) {
            EamWorkOrder eamWorkOrder = eamWorkOrderOpt.get();
            if (eamWorkOrderService.isStaffQualify(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"), eamWorkOrder.getWorkOrderNumber())) {
                return createBatchCheckInInformationResponse(eamWorkOrder);
            }else throw new GenericException("Staff not qualified to view service events for work order number: " + eamWorkOrder.getWorkOrderNumber());
        }

        else throw new GenericException("Preventive Work order not found for asset number: " + assetNumber);
    }

    private BatchCheckInInformationResponse createBatchCheckInInformationResponse(EamWorkOrder workOrder) {
        BatchCheckInInformationResponse response = new BatchCheckInInformationResponse();
        response.setWorkOrderNumber(String.valueOf(workOrder.getWorkOrderNumber()));
        response.setAssetNumber(String.valueOf(workOrder.getAssetNumber()));
        response.setWOType(workOrder.getWorkOrderType());
        response.setSerialNumber(workOrder.getSerialNumber());
        response.setWorkOrderStatus(workOrder.getWorkOrderStatus());
        return response;
    }

    private BatchCheckInInformationResponse createBatchCheckInInformationResponse(MemmsWorkOrder workOrder) {
        BatchCheckInInformationResponse response = new BatchCheckInInformationResponse();
        response.setWorkOrderNumber(String.valueOf(workOrder.getWorkOrderNumber()));
        response.setAssetNumber(String.valueOf(workOrder.getAssetNumber()));
        response.setWOType(workOrder.getWorkOrderType());
        response.setSerialNumber(workOrder.getSerialNumber());
        response.setWorkOrderStatus(workOrder.getWorkOrderStatus());
        return response;
    }

    @Transactional
    public String batchCheckOut(List<BatchCheckInRequest> batchCheckInRequestList) throws GenericException {
        List<ServiceEvent> serviceEvents = retrieveAndSignOutServiceEvents(batchCheckInRequestList);
        List<MemmsWorkOrder> workOrders = updateWorkOrderStatus(serviceEvents);
//        updateEquipmentStatus(workOrders);
        return "Success";
    }

    private List<ServiceEvent> retrieveAndSignOutServiceEvents(List<BatchCheckInRequest> batchCheckInRequestList) {
        // Step 1: Retrieve all ServiceEvent objects related to the seNums in batchCheckInRequestList
        List<Integer> seNums = batchCheckInRequestList.stream()
                .map(BatchCheckInRequest::getServiceEventNumber)
                .collect(Collectors.toList());
        List<ServiceEvent> serviceEvents = serviceEventRepository.findAllBySeNumIn(seNums);

        // Step 2: Update their seStatus to "Checked Out"
        String name = ((HashMap<String, String>) ThreadLocalUtil.get()).get("displayName");
        Date currentDate = new Date();
        serviceEvents.forEach(serviceEvent -> {
            serviceEvent.setSeStatus(Checked_Out.getDisplayValue());
            serviceEvent.setSeCheckOutConfirmedBy(name);
            serviceEvent.setSeCheckOutDatetime(currentDate);
        });
        serviceEventRepository.saveAll(serviceEvents);

        // Filter and return only the service events with serviceStatus "PM Pass"
        return serviceEvents.stream()
                .filter(serviceEvent -> PM_Complete.getDisplayValue().equals(serviceEvent.getServiceStatus()) || CM_Complete.getDisplayValue().equals(serviceEvent.getServiceStatus()))
                .collect(Collectors.toList());
    }

    private List<MemmsWorkOrder> updateWorkOrderStatus(List<ServiceEvent> serviceEvents) {
        // Step 3: Retrieve all WorkOrder objects related to the workOrderNumbers in the ServiceEvent objects
        List<Integer> workOrderNumbers = serviceEvents.stream()
                .map(ServiceEvent::getWorkOrderNumber)
                .collect(Collectors.toList());
        List<MemmsWorkOrder> workOrders = memmsWorkOrderRepository.findAllByWorkOrderNumberIn(workOrderNumbers);

        // Step 4: Update their workOrderStatus to "Pending Complete"
        workOrders.forEach(workOrder -> workOrder.setWorkOrderStatus(Pending_Submit.getDisplayValue()));
        memmsWorkOrderRepository.saveAll(workOrders);

        return workOrders;
    }

    private void updateEquipmentStatus(List<MemmsWorkOrder> workOrders) {
        // Step 5: Retrieve all MemmsEquipment objects related to the assetNumbers in the WorkOrder objects
        List<Integer> assetNumbers = workOrders.stream()
                .map(MemmsWorkOrder::getAssetNumber)
                .collect(Collectors.toList());
        List<MemmsEquipment> equipments = memmsEquipmentRepository.findAllByAssetNumberIn(assetNumbers);

        // Step 6: Update their equipmentStatus to "Ready to Use"
        equipments.forEach(equipment -> equipment.setEquipmentStatus(Ready_For_Use.getDisplayValue()));
        memmsEquipmentRepository.saveAll(equipments);
    }

    public ServiceEventView view(ServiceEventViewReq viewReq) throws GenericException {
        ServiceEvent visit = serviceEventRepository.findBySeNum(viewReq.getSeNum());
        if(visit==null){
            log.error("ServiceEvent not found for seNum: {}", viewReq.getSeNum());
            throw new GenericException("ServiceEvent not found for seNum: " + viewReq.getSeNum());
        }
        ServiceEventView view = new ServiceEventView();
        view.setServiceStatus(ServiceStatus.getPositionByName(visit.getServiceStatus()));
        view.setSeCheckInDatetime(visit.getSeCheckInDatetime());
        view.setSeCheckOutDatetime(visit.getSeCheckOutDatetime());
        view.setSeCheckOutConfirmedBy(visit.getSeCheckOutConfirmedBy());
        view.setSeOldEquipmentStatus(EquipmentStatus.getPositionByName(visit.getSeOldEquipmentStatus()));
        view.setSeCurrentEquipmentStatus(EquipmentStatus.getPositionByName(visit.getSeCurrentEquipmentStatus()));
        view.setWoOldSubStatus(visit.getWoOldSubStatus());
        view.setWoSubStatus(WorkOrderStatus.getPositionByName(visit.getWoSubStatus()));
        view.setWoNewSubStatus(WorkOrderStatus.getPositionByName(visit.getWoNewSubStatus()));
        view.setRemarks(visit.getSeRemark());
        view.setSeStatus(SeStatus.getPositionByName(visit.getSeStatus()));
        view.setEngineerName(visit.getMaintStaffName());
        view.setFollowUpActions(FollowUpActions.getPositionByName(visit.getFollowUpActions()));
        view.setQuotationAcknowledgement(visit.getQuotation_acknowledgment());
        view.setCondemnationAcknowledgement(visit.getCondemnation_acknowledgment());
        view.setNextFollowUpDetails(NextFollowUpDetails.getPositionByName(visit.getNextFollowUpDetails()));
        view.setNextServiceDate(visit.getNextServiceExpectedCompleteDtm());
        view.setAttachments(fileData(String.valueOf(viewReq.getSeNum())));
        view.setLastSavedDtm(visit.getLastSavedDtm());
        view.setEngineerEmail(visit.getMaintStaffEmail());
        view.setEngineerPhone(visit.getMaintStaffPhone());
        view.setRequestedTime(visit.getRequestedTime());
        view.setRequestedBy(visit.getRequestedBy());
        view.setCollectionTime(visit.getCollectionTime());
        view.setCollectionConfirmed(visit.getCollectionConfirmed());
        view.setAttendanceTime(visit.getAttendanceTime());
        view.setAttendedBy(visit.getAttendedBy());
        view.setReturnTime(visit.getReturnTime());
        view.setReturnConfirmed(visit.getReturnConfirmed());

        return view;
    }

    public List<FileData> fileData(String visitCode) {
        List<FileData> fileDataList = new ArrayList<>();
        List<ServiceEventFile> files = maintenanceVisitFileRepository.findAllByVisitCode(visitCode);
        for (ServiceEventFile file : files) {
            FileData data = new FileData();
            data.setId(file.getId());
            data.setFileName(file.getFile_name());
            fileDataList.add(data);
        }
        return fileDataList;
    }

    /**
     * Uploads a file associated with a specific service event.
     *
     * This method performs the following steps:
     * 1. Validates the file name length to ensure it does not exceed 50 characters.
     * 2. Generates a unique file path using a UUID and uploads the file to the SMB server.
     * 3. Creates a `ServiceEventFile` object to store metadata about the uploaded file.
     *    - Associates the file with a service event if a valid `serviceEventId` is provided.
     * 4. Saves the file metadata to the database.
     * 5. Returns a `ServiceEventFileInfo` object containing the file ID and name.
     *
     * @param fileName The name of the file being uploaded.
     * @param file The file to be uploaded as a `MultipartFile` object.
     * @param serviceEventId The unique identifier of the service event to associate the file with.
     * @return A `ServiceEventFileInfo` object containing the uploaded file's ID and name.
     * @throws GenericException If the file name exceeds 50 characters.
     * @throws IOException If an error occurs during the file upload process.
     */
    public ServiceEventFileInfo uploadServiceEventFile(String fileName, MultipartFile file, String serviceEventId) throws GenericException, IOException {
        if (fileName.length()>50){
            throw new GenericException("The file name is not allowed >50 characters.");
        }

        String filePath = "maintenance_visit_file\\" + UUID.randomUUID() + "\\" + fileName;
        smbService.uploadFile(filePath, file);

        ServiceEventFile visitFile = new ServiceEventFile();
        if (!"0".equals(serviceEventId)) {
            visitFile.setVisitCode(serviceEventId);
        }
        visitFile.setFile_path(filePath);
        visitFile.setFile_name(fileName);
        visitFile.setCreated_by((String) ((Map<String, Object>) ThreadLocalUtil.get()).get("corpId"));
        visitFile.setCreated_dtm(Date.from(Instant.now()));

        ServiceEventFile savedFile = maintenanceVisitFileRepository.save(visitFile);
        ServiceEventFileInfo fileInfo = new ServiceEventFileInfo();
        fileInfo.setFileId(savedFile.getId());
        fileInfo.setFileName(fileName);
        return fileInfo;
    }

    public void downloadFile(int fileId, HttpServletResponse response) throws IOException, GenericException {
        Optional<ServiceEventFile> fileOpt = maintenanceVisitFileRepository.findById(fileId);
        String filePath = null;
        if (fileOpt.isPresent()) {
            filePath = fileOpt.get().getFile_path();
        }
            smbService.downloadFileAsStream(filePath, response);

    }
    @Transactional(rollbackOn = Exception.class)
    public void deleteFile(int fileId) throws GenericException {
        Optional<ServiceEventFile> fileOpt = maintenanceVisitFileRepository.findById(fileId);
        if (fileOpt.isPresent()) {
            ServiceEventFile file = fileOpt.get();
            maintenanceVisitFileRepository.delete(file);
            smbService.deleteFile(file.getFile_path());
        }
    }

    @Transactional(rollbackOn = Exception.class)
    public void cancelServiceEvent(int seNum) throws GenericException {
        ServiceEvent serviceEvent = serviceEventRepository.findBySeNum(seNum);
        if(serviceEvent==null)
            throw new GenericException("Service event does not exist");

        if(serviceEvent.getCorpId()!=null&&(String) ((Map<String, Object>) ThreadLocalUtil.get()).get("corpId")!=null){

            if(!serviceEvent.getCorpId().equals((String) ((Map<String, Object>) ThreadLocalUtil.get()).get("corpId")))
                throw new GenericException("Service event does not belongs to current user");
        }else {
            if(!serviceEvent.getMaintStaffId().equals(authService.getUserInfo().getStaffId()))
                throw new GenericException("Service event does not belongs to current user");

        }

        if(serviceEvent.getSeStatus().equals(Checked_Out.getDisplayValue()))
            throw new GenericException("Service event checked out. Can not cancel");

        MemmsWorkOrder workOrder = memmsWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber());

        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(memmsWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber()).getAssetNumber());
        EquipmentStatusLog equipmentStatusLog = equipmentStatusLogRepository.findTopBySeNumOrderByIdAsc(seNum);
        if(equipmentStatusLog !=null && StringUtils.hasLength(equipmentStatusLog.getEquipmentStatusOld())){
            memmsEquipment.setEquipmentStatus(equipmentStatusLog.getEquipmentStatusOld());
        }

        equipmentStatusLogRepository.deleteBySeNum(seNum);

        int workOrderNumber = serviceEvent.getWorkOrderNumber();

        MemmsWorkOrderApprovalLog memmsWorkOrderApprovalLog = memmsWorkOrderApprovalLogRepository
                .findTopByWorkOrderNumberOrderByIdDesc(workOrder.getWorkOrderNumber());

        if (serviceEventRepository.countByWorkOrderNumberAndSeTypeNotIn(
                workOrderNumber, Arrays.asList(SeType.HA_Info.getDisplayValue(), SeType.Supplementary.getDisplayValue())) <= 1) {
            workOrder.setWorkOrderStatus(Unattended.getDisplayValue());
        } else if(memmsWorkOrderApprovalLog != null && memmsWorkOrderApprovalLog.getApprovalAction().equals("RETURN")){
            workOrder.setWorkOrderStatus(Pending_Resubmit.getDisplayValue());
        }else {
            workOrder.setWorkOrderStatus(serviceEvent.getWoOldSubStatus());
        }

        deleteFiles(serviceEvent.getSeNum());
        maintenanceVisitFileRepository.deleteByVisitCode(String.valueOf(serviceEvent.getSeNum()));
        serviceEventRepository.delete(serviceEvent);
        memmsWorkOrderRepository.save(workOrder);
    }

    private void deleteFiles(Integer seNum) throws GenericException {
        List<ServiceEventFile> serviceEventFiles = maintenanceVisitFileRepository.findAllByVisitCode(String.valueOf(seNum));
        if(serviceEventFiles!=null && serviceEventFiles.size()>0){
            for (ServiceEventFile serviceEventFile : serviceEventFiles) {
                deleteFile(serviceEventFile.getId());
            }
        }
        maintenanceVisitFileRepository.deleteAllInBatch(serviceEventFiles);
    }

    public ServiceEventCheckoutCount checkoutListCount() {
        ServiceEventCheckoutCount count = new ServiceEventCheckoutCount();
        count.setCheckoutCount(
                serviceEventRepository.checkOutListCount(
                        ((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"),
                        Arrays.asList(Checked_In.getDisplayValue(), Pending_Checkout.getDisplayValue())
                )
        );

        return count;

    }

    public boolean validateCheckout(Integer assetNumber, Integer workOrderNumber) {
        log.info(memmsEquipmentRepository.countOngoingWorkOrders(assetNumber, workOrderNumber) + "");
        return memmsEquipmentRepository.countOngoingWorkOrders(assetNumber, workOrderNumber) > 0;
    }

    /**
     * Creates a new workshop service event.
     *
     * This method handles the creation of a workshop service event based on the provided request.
     * It validates the input, checks for existing service events, and creates a new service event
     * record in the database. The method supports two scenarios: when the equipment is collected
     * and when it is not collected.
     *
     * @param createWorkshopSeRequest The request object containing details for creating the workshop service event.
     * @return A ServiceEventRecord object representing the created service event.
     * @throws GenericException If validation fails or an error occurs during the creation process.
     */
    @Transactional
    public ServiceEventRecord createWorkshopServiceEvent(CreateWorkshopSeRequest createWorkshopSeRequest) throws GenericException {
        // Retrieve the equipment details based on the asset number from the request
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(createWorkshopSeRequest.getAssetNumber());

        if((memmsEquipment.getEquipmentCollectedBy()!= null && !memmsEquipment.getEquipmentCollectedBy().isEmpty()) &&
                !memmsEquipment.getEquipmentCollectedBy().equals(((HashMap<String, String>) ThreadLocalUtil.get()).get("company"))) {
            throw new GenericException("The workshop service event can only be created by the company that collected the equipment.");
        }

        // Check if the service event is not collected
        if (createWorkshopSeRequest.getIsCollected() == false) {

            // Validate if a service event already exists for the given work order number
            if (serviceEventRepository.countCheckedInServiceEventsByWorkOrderNumber(createWorkshopSeRequest.getWorkOrderNumber()) > 0) {
                throw new GenericException("Service event already checked in for work order number: " + createWorkshopSeRequest.getWorkOrderNumber());
            }

            // Retrieve user details from the thread-local context
            String name = ((Map<String, String>) ThreadLocalUtil.get()).get("name");
            log.info("User name from ThreadLocal: {}", name);

            // Generate a timestamp and get the current date
            Date currentDate = new Date();
            int timestamp = Math.abs((int) System.currentTimeMillis());
            log.info("Timestamp: {}", timestamp);

            // Check if the work order exists in the database
            MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(createWorkshopSeRequest.getWorkOrderNumber());
            MaintStaff maintStaff = maintStaffRepository.findByStaffId(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"));
            EamWorkOrder eamWorkOrder = null;
            String woOldSubStatus = null;

            if (memmsWorkOrder != null) {
                woOldSubStatus = memmsWorkOrder.getWorkOrderStatus();
                // Validate the asset number and update the work order status if necessary
                if (!Objects.equals(createWorkshopSeRequest.getAssetNumber(), memmsWorkOrder.getAssetNumber())) {
                    throw new GenericException("The asset number does not match the record");
                }
//                if (!memmsWorkOrder.getWorkOrderStatus().equals(Attended.getDisplayValue())) {
//                    memmsWorkOrder.setWorkOrderStatus(Attended.getDisplayValue());
//                    memmsWorkOrderRepository.save(memmsWorkOrder);
//                }
            } else {
                woOldSubStatus = Unattended.getDisplayValue();
                // Handle the case where the work order exists in the external system (EAM)
                eamWorkOrder = eamWorkOrderRepository.findByWorkOrderNumber(createWorkshopSeRequest.getWorkOrderNumber());
                if (eamWorkOrder == null) {
                    throw new GenericException("EamWorkOrder not found for work order number: " + createWorkshopSeRequest.getWorkOrderNumber());
                }
                if (!Objects.equals(createWorkshopSeRequest.getAssetNumber(), eamWorkOrder.getAssetNumber())) {
                    throw new GenericException("The asset number does not match the record");
                }
                // Copy details from the EAM work order to create a new MEMMS work order
                memmsWorkOrder = new MemmsWorkOrder();
                BeanUtils.copyProperties(eamWorkOrder, memmsWorkOrder);
                memmsWorkOrder.setWorkOrderStatus(Unattended.getDisplayValue());
                memmsWorkOrder.setWoSavedToEam("No");
                memmsWorkOrder.setWorkOrderCreationBy(name);
                memmsWorkOrder.setWorkOrderCreationDateTime(currentDate);
                memmsWorkOrder.setLastUpdatedBy(name);
                memmsWorkOrder.setLastUpdateDateTime(currentDate);
                memmsWorkOrder.setLastAttendedBy(name);
                memmsWorkOrder.setLastAttendedByStaffNum(maintStaff.getStaffNum());
                memmsWorkOrderRepository.save(memmsWorkOrder);
            }

            // Create and save a new ServiceEvent record
            ServiceEvent serviceEvent = new ServiceEvent();
            serviceEvent.setWorkOrderNumber(Integer.valueOf(createWorkshopSeRequest.getWorkOrderNumber()));
            serviceEvent.setSeOldEquipmentStatus(memmsEquipment.getEquipmentStatus());
            serviceEvent.setSeNum(timestamp);
            serviceEvent.setMaintStaffName(name);
            serviceEvent.setMaintStaffId(maintStaff.getStaffId());
            serviceEvent.setMaintStaffEmail(maintStaff.getEmail());
            serviceEvent.setMaintStaffPhone(maintStaff.getPhoneNum());
            serviceEvent.setSeCheckInDatetime(currentDate);
            serviceEvent.setSeStatus(Await_Collect.getDisplayValue());
            serviceEvent.setScheduledCollectedDate(createWorkshopSeRequest.getExpectedCollectionDate());
            serviceEvent.setSeType(Workshop.getDisplayValue());
            serviceEvent.setRequestedTime(new Date());
            serviceEvent.setRequestedBy(((Map<String, Object>) ThreadLocalUtil.get()).get("name").toString());
            serviceEvent.setCreatedBy(name);
            serviceEvent.setCreatedDtm(currentDate);
            serviceEvent.setModifiedBy(name);
            serviceEvent.setLastSavedDtm(currentDate);
            serviceEvent.setModifiedDtm(currentDate);
            serviceEvent.setCanUpdate(true);
            //TODO
//            List<ServiceEvent> serviceEvents1 = serviceEventRepository
//                    .findByWorkOrderNumberAndSeTypeNotInOrderByIdDesc(
//                            serviceEvent.getWorkOrderNumber(),
//                            Arrays.asList(SeType.HA_Info.getDisplayValue(), SeType.Supplementary.getDisplayValue())
//                    );

           serviceEvent.setWoOldSubStatus(woOldSubStatus);
            serviceEventRepository.save(serviceEvent);

            // Convert the ServiceEvent entity to a ServiceEventRecord and return it
            return convertToRecord(serviceEvent);

        } else {
            // Handle the case where the service event is collected
            if (serviceEventRepository.countCheckedInServiceEventsByWorkOrderNumber(createWorkshopSeRequest.getWorkOrderNumber()) > 0) {
                throw new GenericException("Service event already checked in for work order number: " + createWorkshopSeRequest.getWorkOrderNumber());
            }

            // Retrieve user details and generate a timestamp
            String name = ((Map<String, String>) ThreadLocalUtil.get()).get("name");
            log.info("User name from ThreadLocal: {}", name);
            Date currentDate = new Date();
            int timestamp = Math.abs((int) System.currentTimeMillis());
            log.info("Timestamp: {}", timestamp);

            // Check if the work order exists in the database
            MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(createWorkshopSeRequest.getWorkOrderNumber());
            MaintStaff maintStaff = maintStaffRepository.findByStaffId(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"));
            EamWorkOrder eamWorkOrder = null;
            String woOldSubStatus = null;

            if (memmsWorkOrder != null) {
                woOldSubStatus = memmsWorkOrder.getWorkOrderStatus();
                // Validate the asset number and update the work order status if necessary
                if (!Objects.equals(createWorkshopSeRequest.getAssetNumber(), memmsWorkOrder.getAssetNumber())) {
                    throw new GenericException("The asset number does not match the record");
                }
                if (!memmsWorkOrder.getWorkOrderStatus().equals(Attended.getDisplayValue())) {
                    memmsWorkOrder.setWorkOrderStatus(Attended.getDisplayValue());
                    memmsWorkOrderRepository.save(memmsWorkOrder);
                }
            } else {
                woOldSubStatus = Unattended.getDisplayValue();
                // Handle the case where the work order exists in the external system (EAM)
                eamWorkOrder = eamWorkOrderRepository.findByWorkOrderNumber(createWorkshopSeRequest.getWorkOrderNumber());
                if (eamWorkOrder == null) {
                    throw new GenericException("EamWorkOrder not found for work order number: " + createWorkshopSeRequest.getWorkOrderNumber());
                }
                if (!Objects.equals(createWorkshopSeRequest.getAssetNumber(), eamWorkOrder.getAssetNumber())) {
                    throw new GenericException("The asset number does not match the record");
                }
                // Copy details from the EAM work order to create a new MEMMS work order
                memmsWorkOrder = new MemmsWorkOrder();
                BeanUtils.copyProperties(eamWorkOrder, memmsWorkOrder);
                memmsWorkOrder.setWorkOrderStatus(Attended.getDisplayValue());
                memmsWorkOrder.setWoSavedToEam("No");
                memmsWorkOrder.setWorkOrderCreationBy(name);
                memmsWorkOrder.setWorkOrderCreationDateTime(currentDate);
                memmsWorkOrder.setLastUpdatedBy(name);
                memmsWorkOrder.setLastUpdateDateTime(currentDate);
                memmsWorkOrder.setLastAttendedBy(name);
                memmsWorkOrder.setLastAttendedByStaffNum(maintStaff.getStaffNum());
                memmsWorkOrderRepository.save(memmsWorkOrder);
            }

            // Create and save a new ServiceEvent record
            ServiceEvent serviceEvent = new ServiceEvent();
            serviceEvent.setWorkOrderNumber(Integer.valueOf(createWorkshopSeRequest.getWorkOrderNumber()));
            serviceEvent.setSeNum(timestamp);
            serviceEvent.setSeOldEquipmentStatus(memmsEquipment.getEquipmentStatus());
            serviceEvent.setMaintStaffName(name);
            serviceEvent.setMaintStaffId(maintStaff.getStaffId());
            serviceEvent.setMaintStaffEmail(maintStaff.getEmail());
            serviceEvent.setMaintStaffPhone(maintStaff.getPhoneNum());
            serviceEvent.setSeCheckInDatetime(currentDate);
            serviceEvent.setSeStatus(Collected.getDisplayValue());
            serviceEvent.setSeType(Workshop.getDisplayValue());
            serviceEvent.setRequestedTime(new Date());
            serviceEvent.setRequestedBy(((Map<String, Object>) ThreadLocalUtil.get()).get("name").toString());
            serviceEvent.setCollectionTime(new Date());
            serviceEvent.setCollectionConfirmed("SYSTEM");
            serviceEvent.setCreatedBy(name);
            serviceEvent.setCreatedDtm(currentDate);
            serviceEvent.setModifiedBy(name);
            serviceEvent.setModifiedDtm(currentDate);
            serviceEvent.setLastSavedDtm(currentDate);
            serviceEvent.setCanUpdate(true);
            //TODO
            List<ServiceEvent> serviceEvents1 = serviceEventRepository
                    .findByWorkOrderNumberAndSeTypeNotInOrderByIdDesc(
                            serviceEvent.getWorkOrderNumber(),
                            Arrays.asList(SeType.HA_Info.getDisplayValue(), SeType.Supplementary.getDisplayValue())
                    );

            serviceEvent.setWoOldSubStatus(woOldSubStatus);

            //TODO

            // 1. Find all work orders for the asset number
            List<MemmsWorkOrder> workOrders = memmsWorkOrderRepository.findAllByAssetNumber(createWorkshopSeRequest.getAssetNumber());
            List<Integer> workOrderNumbers = workOrders.stream()
                    .map(MemmsWorkOrder::getWorkOrderNumber)
                    .collect(Collectors.toList());

            // 2. Find all service events for those work orders
            List<ServiceEvent> serviceEvents = serviceEventRepository.findAllByWorkOrderNumberIn(workOrderNumbers);

            // 3. Check for any "In Progress" service event
            Optional<ServiceEvent> inProgressEventOpt = serviceEvents.stream()
                    .filter(se -> In_Progress.getDisplayValue().equals(se.getSeStatus()))
                    .findAny();

            // 4. Check for any "Await Return" service event
            Optional<ServiceEvent> awaitReturnEventOpt = serviceEvents.stream()
                    .filter(se -> Await_Return.getDisplayValue().equals(se.getSeStatus()))
                    .findAny();

            serviceEventRepository.save(serviceEvent);

            if (inProgressEventOpt.isPresent()||awaitReturnEventOpt.isPresent()) {
                // 4. Check if equipmentCollectedBy matches user's company
                String userCompany = ((HashMap<String, String>) ThreadLocalUtil.get()).get("company");
                if (memmsEquipment.getEquipmentCollectedBy() != null &&
                        memmsEquipment.getEquipmentCollectedBy().equals(userCompany)) {
                    WorkOrderCheckInRequest workOrderCheckInRequest = new WorkOrderCheckInRequest();
                    workOrderCheckInRequest.setWorkOrderNumber(String.valueOf(createWorkshopSeRequest.getWorkOrderNumber()));
                    workOrderCheckInRequest.setAssetNumber(String.valueOf(createWorkshopSeRequest.getAssetNumber()));
                    workOrderCheckInRequest.setSeNum(serviceEvent.getSeNum());
                    workOrderCheckInRequest.setFileId(0); // Assuming no file is uploaded for this case
                    checkInWorkshopWorkOrder(workOrderCheckInRequest);

                    //Change the status to "In Progress" for the service events that is related to the asset number and has the
                    // status "Await Return"
                    editAwaitReturn(createWorkshopSeRequest.getAssetNumber());
                }
            }

            // Convert the ServiceEvent entity to a ServiceEventRecord and return it
            return convertToRecord(serviceEvent);
        }
    }

    /**
     * Edits an existing workshop service event.
     *
     * This method retrieves a service event by its unique identifier (seNum) and updates its
     * expected collection date if the service event is eligible for updates. It also ensures
     * that the user has the necessary permissions to perform the update and that the service
     * event has not already been checked out. The method updates related work order details
     * and saves the changes to the database.
     *
     * @param editWorkshopSeRequest The request object containing the service event identifier (seNum)
     *                              and the new expected collection date.
     * @return A ServiceEventRecord object representing the updated service event.
     * @throws GenericException If the service event is not found, has already been checked out,
     *                          the user is not authorized, or updates are not allowed.
     */
    public ServiceEventRecord editWorkshopServiceEvent(EditWorkshopSeRequest editWorkshopSeRequest) throws GenericException {
        // Retrieve the ServiceEvent
        ServiceEvent serviceEvent = serviceEventRepository.findBySeNum(editWorkshopSeRequest.getSeNum());
        if (serviceEvent == null) {
            log.error("ServiceEvent not found for seNum: {}", editWorkshopSeRequest.getSeNum());
            throw new GenericException("ServiceEvent not found for seNum: " + editWorkshopSeRequest.getSeNum());
        } else if (serviceEvent.getSeStatus().equals(Checked_Out.getDisplayValue())) {
            log.error("Service event already checked out for seNum: {}", editWorkshopSeRequest.getSeNum());
            throw new GenericException("Service event already checked out for seNum: " + editWorkshopSeRequest.getSeNum() + ". Please refresh the page.");
        }

        // Check if the user is authorized to update the service event
        if (!Objects.equals(((Map<String, Integer>) ThreadLocalUtil.get()).get("staffId"), serviceEvent.getMaintStaffId())) {
            throw new GenericException("Staff not qualified to submit service events form for Service Event: " + serviceEvent.getSeNum());
        }

        // Update the expected collection date if updates are allowed
        if (serviceEvent.getCanUpdate()) {
            serviceEvent.setScheduledCollectedDate(editWorkshopSeRequest.getExpectedCollectionDate());
            serviceEvent.setModifiedBy(((Map<String, String>) ThreadLocalUtil.get()).get("name"));
            serviceEvent.setModifiedDtm(new Date());
            serviceEvent.setLastSavedDtm(new Date());
            serviceEventRepository.save(serviceEvent);

            // Update related work order details
            MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber());
            MaintStaff maintStaff = maintStaffRepository.findByStaffId(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"));
            memmsWorkOrder.setLastAttendedBy(((Map<String, String>) ThreadLocalUtil.get()).get("name"));
            memmsWorkOrder.setLastAttendedByStaffNum(maintStaff.getStaffNum());
            memmsWorkOrder.setLastUpdatedBy(((Map<String, String>) ThreadLocalUtil.get()).get("name"));
            memmsWorkOrder.setLastUpdateDateTime(new Date());
            memmsWorkOrderRepository.save(memmsWorkOrder);
        } else {
            throw new GenericException("This service event is not allowed to be updated.");
        }

        // Prepare and return the updated service event record
        return convertToRecord(serviceEvent);
    }

    /**
     * Updates the status of all ServiceEvents with the status "Await Return" for a given asset number.
     *
     * This method retrieves all ServiceEvents associated with the provided asset number
     * that have the status "Await Return" and updates their status to "In Progress".
     * It also updates the `modifiedBy` and `modifiedDtm` fields for each ServiceEvent.
     *
     * @param assetNumber The unique identifier of the equipment asset whose ServiceEvents need to be updated.
     * @return A message indicating the result of the operation, either success or no matching ServiceEvents found.
     */
    public String editAwaitReturn(Integer assetNumber) {
        String name = ((Map<String, String>) ThreadLocalUtil.get()).get("name");
        Date currentDate = new Date();

        // Find and update ServiceEvents in a single query
        List<ServiceEvent> serviceEvents = serviceEventRepository.findAwaitCollectEventsByAssetNumber(assetNumber, Await_Return.getDisplayValue());

        if (serviceEvents.isEmpty()) {
            return "No ServiceEvents found with status Await Return for the given assetNumber.";
        }

        for (ServiceEvent serviceEvent : serviceEvents) {
            serviceEvent.setSeStatus(SeStatus.In_Progress.getDisplayValue());
            serviceEvent.setModifiedBy(name);
            serviceEvent.setModifiedDtm(currentDate);
        }

        serviceEventRepository.saveAll(serviceEvents);

        return "Successfully updated ServiceEvents to In Progress.";
    }

    /**
     * Retrieves a list of workshop work orders associated with a specific asset number.
     *
     * This method fetches the equipment details for the given asset number and retrieves
     * all workshop service events associated with it. The service events are categorized
     * into two groups based on their status: "Collected" and "In Progress". The response
     * is prepared accordingly, indicating whether the operation was successful or failed.
     *
     * @param assetNumber The unique identifier of the equipment asset for which the workshop service events are to be retrieved.
     * @return A WorkshopWOList object containing the categorized service events and their details.
     * @throws GenericException If the equipment associated with the given asset number is not found.
     */
    public WorkshopWOList returnWorkshopServiceEvent(Integer assetNumber) throws GenericException {
        // Retrieve the equipment details
        WorkshopWOList workshopWOList = new WorkshopWOList();
        MemmsEquipment equipment = memmsEquipmentRepository.findByAssetNumber(assetNumber);
        if (equipment == null) {
            throw new GenericException("Equipment not found for asset number: " + assetNumber);
        }

        // Retrieve all workshop service events for the given asset number
        String maintenanceBody = equipment.getEquipmentCollectedBy();
        List<ServiceEvent> serviceEvents = serviceEventRepository.findAllByAssetNumberSeTypeAndMaintenanceBody(assetNumber, Workshop.getDisplayValue(), maintenanceBody);

        // Separate events by status
        List<ServiceEvent> collectedEvents = serviceEvents.stream()
                .filter(event -> Collected.getDisplayValue().equals(event.getSeStatus()))
                .collect(Collectors.toList());

        List<ServiceEvent> inProgressEvents = serviceEvents.stream()
                .filter(event -> In_Progress.getDisplayValue().equals(event.getSeStatus()))
                .collect(Collectors.toList());

        // Prepare the response
        WorkshopWOList.Maintenance maintenanceResponse = new WorkshopWOList.Maintenance();
        List<WorkshopWOList.Maintenance> maintenanceList = new ArrayList<>();
        workshopWOList.setMaintenanceList(maintenanceList);
        maintenanceList.add(maintenanceResponse);
        maintenanceResponse.setMaintenanceBody(equipment.getEquipmentCollectedBy());

        if (!collectedEvents.isEmpty()) {
            // Failed case: Collected status events exist
            workshopWOList.setType("Failed");
            maintenanceResponse.setWorkOrderInfoList(collectedEvents.stream()
                    .map(event -> new WorkshopWOList.WorkOrderInfo(
                            event.getWorkOrderNumber(),
                            event.getSeNum(),
                            SeType.getPositionByName(event.getSeType()),
                            SeStatus.getPositionByName(event.getSeStatus()),
                            event.getSeRemark(),
                            equipment.getEquipmentCollectedBy(),
                            event.getScheduledCollectedDate(),
                            convertToRecord(event)
                    ))
                    .collect(Collectors.toList()));
        } else {
            // Check if any "In Progress" events have a null service status
            List<ServiceEvent> nullStatusEvents = inProgressEvents.stream()
                    .filter(event -> event.getServiceStatus() == null)
                    .collect(Collectors.toList());

            if (!nullStatusEvents.isEmpty()) {
                // Failed case: Some "In Progress" events have a null service status
                workshopWOList.setType("Failed");
                maintenanceResponse.setWorkOrderInfoList(nullStatusEvents.stream()
                        .map(event -> new WorkshopWOList.WorkOrderInfo(
                                event.getWorkOrderNumber(),
                                event.getSeNum(),
                                SeType.getPositionByName(event.getSeType()),
                                SeStatus.getPositionByName(event.getSeStatus()),
                                event.getSeRemark(),
                                equipment.getEquipmentCollectedBy(),
                                event.getScheduledCollectedDate(),
                                convertToRecord(event)
                        ))
                        .collect(Collectors.toList()));
            } else {
                // Success case: All "In Progress" events have a non-null service status
                workshopWOList.setType("Success");
                maintenanceResponse.setWorkOrderInfoList(inProgressEvents.stream()
                        .map(event -> new WorkshopWOList.WorkOrderInfo(
                                event.getWorkOrderNumber(),
                                event.getSeNum(),
                                SeType.getPositionByName(event.getSeType()),
                                SeStatus.getPositionByName(event.getSeStatus()),
                                event.getSeRemark(),
                                equipment.getEquipmentCollectedBy(),
                                event.getScheduledCollectedDate(),
                                convertToRecord(event)
                        ))
                        .collect(Collectors.toList()));
            }
        }
        return workshopWOList;
    }

    /**
     * Confirms the return process for workshop service events.
     *
     * This method processes a list of work order and service event pairs to confirm their return status.
     * It validates the existence of each work order and service event, updates the service event status
     * to "Await Return," and adjusts the equipment status if necessary. Additionally, it logs the changes
     * in the equipment status and updates the modification details for both the service event and the
     * associated work order.
     *
     * @param returnWorkshopSeRequest The request object containing the list of work order and service event pairs
     *                                and optional equipment status updates.
     * @return A success message indicating the operation was completed.
     * @throws GenericException If any validation fails, such as missing work order, service event, or invalid input format.
     */
    @Transactional
    public String returnWorkshopServiceEventConfirm(ReturnWorkshopSeRequest returnWorkshopSeRequest) throws GenericException {
        String name = ((Map<String, String>) ThreadLocalUtil.get()).get("name");
        Date currentDate = new Date();
        for (Integer[] woSePair : returnWorkshopSeRequest.getWoSePair()) {
            if (woSePair.length != 2) {
                throw new GenericException("Invalid woSePair format. Each pair must contain exactly two integers.");
            }

            Integer workOrderNumber = woSePair[0];
            Integer serviceEventNumber = woSePair[1];

            // Find MemmsWorkOrder by workOrderNumber
            MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(workOrderNumber);
            if (memmsWorkOrder == null) {
                throw new GenericException("MemmsWorkOrder not found for work order number: " + workOrderNumber);
            }

            // Find ServiceEvent by serviceEventNumber
            ServiceEvent serviceEvent = serviceEventRepository.findBySeNum(serviceEventNumber);
            if (serviceEvent == null) {
                throw new GenericException("ServiceEvent not found for service event number: " + serviceEventNumber);
            }

            //Set the service event status to "Await Return"
            serviceEvent.setSeStatus(Await_Return.getDisplayValue());

            //Equipment Staus Related
            if(returnWorkshopSeRequest.getSeEquipmentStatus()!=null && serviceEvent.getSeOldEquipmentStatus()!=null){
                //Change Equipment Status
                MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(memmsWorkOrder.getAssetNumber());
                EquipmentStatusLog equipmentStatusLog = new EquipmentStatusLog();

                //if(equipmentStatusLogRepository.findBySeNum(serviceEvent.getSeNum())==null){
                equipmentStatusLog.setAssetNumber(memmsEquipment.getAssetNumber());
                equipmentStatusLog.setEquipmentStatusOld(memmsEquipment.getEquipmentStatus());
                equipmentStatusLog.setWorkOrderNumber(serviceEvent.getWorkOrderNumber());
                equipmentStatusLog.setSeNum(serviceEvent.getSeNum());
                equipmentStatusLog.setCreatedBy(name);
                equipmentStatusLog.setCreatedDtm(currentDate);
                //}else equipmentStatusLog = equipmentStatusLogRepository.findBySeNum(serviceEvent.getSeNum());

                String equipmentStatus = EquipmentStatus.getByPosition(returnWorkshopSeRequest.getSeEquipmentStatus());
                if (equipmentStatus.equals(Out_Of_Service.getDisplayValue())) {
                    memmsEquipment.setEquipmentStatus(Out_Of_Service.getDisplayValue());
                } else if (equipmentStatus.equals(Ready_For_Use.getDisplayValue())) {
                    if (!memmsEquipment.getEquipmentStatus().equals(Ready_For_Use.getDisplayValue())) {
                        memmsEquipment.setEquipmentStatus(Pending_Functional_Check.getDisplayValue());
                    }
                }

                serviceEvent.setSeCurrentEquipmentStatus(memmsEquipment.getEquipmentStatus());
                //Equipment Status Log
                equipmentStatusLog.setEquipmentStatusNew(memmsEquipment.getEquipmentStatus());
                memmsEquipmentRepository.save(memmsEquipment);
                equipmentStatusLogRepository.save(equipmentStatusLog);
            }

            serviceEvent.setModifiedBy(name);
            serviceEvent.setModifiedDtm(currentDate);
            serviceEvent.setLastSavedDtm(currentDate);
            memmsWorkOrder.setLastAttendedBy(name);
            MaintStaff maintStaff = maintStaffRepository.findByStaffId(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"));
            memmsWorkOrder.setLastAttendedByStaffNum(maintStaff.getStaffNum());

            memmsWorkOrderRepository.save(memmsWorkOrder);
            serviceEventRepository.save(serviceEvent);
        }

        // Set the response details
        return "Success";
    }

    /**
     * Processes the checkout confirmation for workshop service events.
     *
     * This method iterates through a list of work order and service event pairs, validates their existence,
     * and updates their statuses to reflect the completion of the return process. It also resets the
     * `equipment_collected_by` field of the associated equipment to null.
     *
     * @param workshopConfirmCheckoutRequest The request object containing the list of work order and service event pairs
     *                                       and the asset number of the equipment.
     * @return A success message indicating the operation was completed.
     * @throws GenericException If any validation fails, such as invalid pair format, missing work order, or service event.
     */
    public String workshopServiceEventCheckout(WorkshopConfirmCheckoutRequest workshopConfirmCheckoutRequest) throws GenericException {
        String name = ((Map<String, String>) ThreadLocalUtil.get()).get("displayName");
        Date currentDate = new Date();
        Integer assetNumber = workshopConfirmCheckoutRequest.getAssetNumber();
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(workshopConfirmCheckoutRequest.getAssetNumber());
        MemmsWorkOrder memmsWorkOrder = null;

        // Loop through the woSePairs
        for (Integer[] woSePair : workshopConfirmCheckoutRequest.getWoSePair()) {
            if (woSePair.length != 2) {
                throw new GenericException("Invalid woSePair format. Each pair must contain exactly two integers.");
            }

            Integer workOrderNumber = woSePair[0];
            Integer serviceEventNumber = woSePair[1];

            // Find MemmsWorkOrder by workOrderNumber
             memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(workOrderNumber);
            if (memmsWorkOrder == null) {
                throw new GenericException("MemmsWorkOrder not found for work order number: " + workOrderNumber);
            }

            // Find ServiceEvent by serviceEventNumber
            ServiceEvent serviceEvent = serviceEventRepository.findBySeNum(serviceEventNumber);
            if (serviceEvent == null) {
                throw new GenericException("ServiceEvent not found for service event number: " + serviceEventNumber);
            }

            // Update ServiceEvent details
            serviceEvent.setSeStatus(SeStatus.Returned.getDisplayValue());
            serviceEvent.setReturnTime(currentDate);
            serviceEvent.setReturnConfirmed(name);
            serviceEvent.setCanUpdate(false);
            serviceEvent.setModifiedBy(name);
            serviceEvent.setModifiedDtm(currentDate);
            serviceEvent.setSeCheckOutDatetime(currentDate);
            serviceEvent.setSeCheckOutConfirmedBy(name);
            serviceEvent.setSeCheckOutConfirmedByEmail(((Map<String, String>) ThreadLocalUtil.get()).get("email"));
            serviceEventRepository.save(serviceEvent);

            // Update MemmsWorkOrder status
            memmsWorkOrder.setWorkOrderStatus(serviceEvent.getWoNewSubStatus());
            memmsWorkOrder.setLastUpdatedBy(name);
            memmsWorkOrder.setLastUpdateDateTime(currentDate);
            memmsWorkOrderRepository.save(memmsWorkOrder);

            try {
                sendNotifyEmail(serviceEvent, memmsEquipment, memmsWorkOrder,  HA_CONTACT, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Reset equipment_collected_by of MemmsEquipment to null
        String oldEquipmentStatus = memmsEquipment.getEquipmentStatus();
        if (memmsEquipment != null) {
            if (workshopConfirmCheckoutRequest.getInputStatusRemark() != null && !workshopConfirmCheckoutRequest.getInputStatusRemark().isEmpty()) {
                try {
                    int status = Integer.parseInt(workshopConfirmCheckoutRequest.getInputStatusRemark());
                    memmsEquipment.setEquipmentStatus(EquipmentStatus.getByPosition(status));
                    if(!Objects.equals(oldEquipmentStatus, EquipmentStatus.getByPosition(status))) {
                        EquipmentStatusLog equipmentStatusLog = new EquipmentStatusLog();
                        equipmentStatusLog.setAssetNumber(memmsEquipment.getAssetNumber());
                        equipmentStatusLog.setEquipmentStatusOld(oldEquipmentStatus);
                        equipmentStatusLog.setEquipmentStatusNew(EquipmentStatus.getByPosition(status));
                        equipmentStatusLog.setWorkOrderNumber(null);
                        equipmentStatusLog.setSeNum(null);
                        equipmentStatusLog.setCreatedBy(name);
                        equipmentStatusLog.setCreatedDtm(currentDate);
                        equipmentStatusLogRepository.save(equipmentStatusLog);
                    }
                } catch (NumberFormatException e) {
                    log.info("Invalid inputStatusRemark: {}. Equipment status not changed.", workshopConfirmCheckoutRequest.getInputStatusRemark());
                    throw new GenericException("Invalid inputStatusRemark: " + workshopConfirmCheckoutRequest.getInputStatusRemark() + ". Please provide a valid status: 0, 1, 2.");
                }
                    performCheckingRequest performCheckingRequest = new performCheckingRequest();
                    performCheckingRequest.setInputStatus(Integer.valueOf(workshopConfirmCheckoutRequest.getInputStatusRemark()));
                    //Send Email
                    try {
                        sendNotifyEmail(null, memmsEquipment, memmsWorkOrder, PERFORM_CHECKING, performCheckingRequest);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
            }
            memmsEquipment.setEquipmentCollectedBy(null);
            memmsEquipmentRepository.save(memmsEquipment);
        }

        return "Success";
    }

    /**
     * Generates a unique 1D barcode hash based on the provided input string.
     *
     * This method processes a JSON string containing "se" (Service Event) and "wo" (Work Order) values,
     * decodes it, and generates a unique 5-character hash using the SHA-256 algorithm. The hash is then
     * saved to the database along with the original JSON input. If a unique hash cannot be generated,
     * an exception is thrown.
     *
     * @param barcodeString The URL-encoded JSON string containing "se" and "wo" values.
     * @param originalJson  The original JSON string for reference and storage.
     * @return A string containing the generated hash and its reverted form, separated by " | ".
     * @throws Exception If an error occurs during JSON parsing, decoding, or hash generation.
     */
    @Transactional
    public String barcode1dGenerator(String barcodeString, String originalJson) throws Exception {
        // Parse the JSON string to extract "se" and "wo"
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode checkoutCodeNode = null;
        try {
            // Decode the URL-encoded string
            String decodedString = URLDecoder.decode(barcodeString, StandardCharsets.UTF_8.name());
            JsonNode rootNode = objectMapper.readTree(decodedString);
            checkoutCodeNode = rootNode.get("CHECKOUTCODE").get(0);
        } catch (IOException e) {
            throw new GenericException("Invalid JSON input: " + e.getMessage());
        }

        // Create and save the Barcode1d object
        Barcode1d barcode1d = new Barcode1d();
        barcode1d.setCheckoutInfo(originalJson);
        barcode1d.setCreateDateTime(new Date());
        barcode1dRepository.save(barcode1d);

        // Retrieve the ID of the saved Barcode1d object
        Integer barcodeId = barcode1d.getId();

        // Generate SHA3-256 hash using the ID
        String input = String.valueOf(barcodeId);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        String fullHash = bytesToHex(hashBytes);

        // Find a unique 5-character hashcode
        String hashcode = null;
        for (int i = 0; i <= fullHash.length() - 5; i += 5) {
            String candidateHashcode = fullHash.substring(i, i + 5);
            if (!barcode1dRepository.existsByHashCode(candidateHashcode)) {
                hashcode = candidateHashcode;
                break;
            }
        }

        if (hashcode == null) {
            throw new GenericException("Unable to generate a unique hashcode.");
        }

        // Update the Barcode1d object with the generated hash
        barcode1d.setHashCode(hashcode.toLowerCase());
        barcode1dRepository.save(barcode1d);

        return hashcode + " | " + revertHashcode(hashcode);
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

public String revertHashcode(String hashcode) throws GenericException {
    // Retrieve the Barcode1d object from the database using the hashcode
    Barcode1d barcode1d = barcode1dRepository.findByHashCode(hashcode);
    if (barcode1d == null) {
        throw new GenericException("Hashcode not found in the database.");
    }

    // Return the original checkout info
    return barcode1d.getCheckoutInfo();
}


    public List<Integer> getActiveWorkOrderNumbersByAssetNumber(Integer assetNumber) {
        return memmsWorkOrderRepository.findActiveWorkOrderNumbersByAssetNumber(
            assetNumber,
            WorkOrderStatus.Reviewed.getDisplayValue(),
            WorkOrderStatus.Closed.getDisplayValue()
        );
    }

    //TODO
    /**
     * Handles the check-in process for a workshop service event and cascades check-in for all related 'Collected' service events by asset number.
     *
     * After the original check-in, finds all work orders and service events for the asset. For each service event with status 'Collected',
     * constructs a new WorkOrderCheckInRequest and recursively checks them in. Returns a list of all checked-in ServiceEventRecords.
     *
     * @param workOrderCheckInRequest The request object for the initial check-in.
     * @return List of ServiceEventRecord for all checked-in workshop service events.
     * @throws GenericException If any validation or check-in fails.
     */
    @Transactional(rollbackOn = Exception.class)
    public List<ServiceEventRecord> checkInWorkshopWorkOrderWithCascade(WorkOrderCheckInRequest workOrderCheckInRequest) throws GenericException {
        // 1. Perform the original check-in
        ServiceEventRecord originalRecord = checkInWorkshopWorkOrder(workOrderCheckInRequest);
        List<ServiceEventRecord> resultList = new ArrayList<>();
        resultList.add(originalRecord);

        // 2. Find all work order numbers by assetNumber
        Integer assetNumber = Integer.parseInt(workOrderCheckInRequest.getAssetNumber());
        List<MemmsWorkOrder> workOrders = memmsWorkOrderRepository.findAllByAssetNumber(assetNumber);
        List<Integer> workOrderNumbers = workOrders.stream()
                .map(MemmsWorkOrder::getWorkOrderNumber)
                .collect(Collectors.toList());
        if (workOrderNumbers.isEmpty()) {
            // If no work orders found, return the original result
            return resultList;
        }

        // 3. Find all ServiceEvents by work order numbers
        List<ServiceEvent> serviceEvents = serviceEventRepository.findAllByWorkOrderNumberIn(workOrderNumbers);
        for (ServiceEvent se : serviceEvents) {
            if (se.getSeStatus() != null && se.getSeStatus().equals(SeStatus.Collected.getDisplayValue())) {
                // 4. Construct new WorkOrderCheckInRequest for each 'Collected' ServiceEvent
                WorkOrderCheckInRequest newReq = new WorkOrderCheckInRequest();
                newReq.setAssetNumber(String.valueOf(assetNumber));
                newReq.setWorkOrderNumber(String.valueOf(se.getWorkOrderNumber()));
                newReq.setSeNum(se.getSeNum());
                newReq.setFileId(0);
                try {
                    ServiceEventRecord rec = checkInWorkshopWorkOrder(newReq);
                    resultList.add(rec);
                } catch (Exception ex) {
                    log.error("Cascade check-in failed for seNum {}: {}", se.getSeNum(), ex.getMessage());
                }
            }
        }
        return resultList;
    }
}
