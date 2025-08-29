package ha.org.hk.memms.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ha.org.hk.memms.component.SmbServer;
import ha.org.hk.memms.enumdata.*;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.AssetDetails;
import ha.org.hk.memms.pojo.dto.WOFileInfo;
import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.*;
import ha.org.hk.memms.pojo.vo.Attachment;
import ha.org.hk.memms.pojo.vo.WorkOrderFilter;
import ha.org.hk.memms.pojo.vo.request.*;
import ha.org.hk.memms.pojo.vo.response.*;
import ha.org.hk.memms.repository.*;
import ha.org.hk.memms.utils.CommonUtil;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.HttpServletBean;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static ha.org.hk.memms.enumdata.SeStatus.*;
import static ha.org.hk.memms.enumdata.SeType.*;
import static ha.org.hk.memms.enumdata.ServiceStatus.CM_Complete;
import static ha.org.hk.memms.enumdata.ServiceStatus.PM_Complete;
import static ha.org.hk.memms.enumdata.WorkOrderStatus.*;

@Service
@Slf4j
public class WorkOrderService {

    @Autowired
    private WorkOrderAddionalInfoRepository workOrderAddionalInfoRepository;
    @Autowired
    private SmbServer smbService;
    @Autowired
    private WorkOrderFileRepository workOrderFileRepository;
    @Autowired
    private MemmsWorkOrderRepository memmsWorkOrderRepository;
    @Autowired
    private WorkOrderApprovalLogRepository workOrderApprovalLogRepository;
    @PersistenceContext
    EntityManager entityManager;
    @Autowired
    private ServiceEventRepository serviceEventRepository;
    @Autowired
    private MemmsEquipmentRepository memmsEquipmentRepository;
    @Autowired
    private ServiceEventFileRepository serviceEventFileRepository;
    @Autowired
    private MaintServInfoRepository maintServInfoRepository;
    @Autowired
    private MaintVendorService maintVendorService;
    @Autowired
    private EamWorkOrderRepository eamWorkOrderRepository;
    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private MBMRepository mbmRepository;
    @Autowired
    private MaintStaffRepository maintStaffRepository;
    @Autowired
    private MemmsWorkOrderApprovalLogRepository memmsWorkOrderApprovalLogRepository;
    @Autowired
    private Barcode1dRepository barcode1dRepository;

    @Transactional(rollbackOn = Exception.class)
    public void deleteWorkOrderByNumber(int workOrderNumber) throws GenericException {
        // Delete from memmsWorkOrderRepository
        List<MemmsWorkOrder> workOrders = memmsWorkOrderRepository.findAllByWorkOrderNumber(workOrderNumber);
        if (workOrders == null || workOrders.isEmpty()) {
            throw new GenericException("Work order not found for work order number: " + workOrderNumber);
        }
        memmsWorkOrderRepository.deleteAll(workOrders);

        // Delete from workOrderAddionalInfoRepository
        List<MemmsWorkOrderAdditionalInfo> additionalInfos = workOrderAddionalInfoRepository.findAllByWorkOrderNumber(workOrderNumber);
        if (additionalInfos != null && !additionalInfos.isEmpty()) {
            workOrderAddionalInfoRepository.deleteAll(additionalInfos);
        }

        // Delete from workOrderFileRepository
        List<MemmsWorkOrderFile> workOrderFiles = workOrderFileRepository.findByWorkOrderNumber(workOrderNumber);
        if (workOrderFiles != null && !workOrderFiles.isEmpty()) {
            workOrderFileRepository.deleteAll(workOrderFiles);
        }
    }


    public WOFileInfo uploadWOFile(String fileName, MultipartFile file) throws IOException {
        String filePath = "work_order_file\\" + UUID.randomUUID() + "\\" + fileName;
        smbService.uploadFile(filePath, file);

        MemmsWorkOrderFile memmsWorkOrderFile = new MemmsWorkOrderFile();
        memmsWorkOrderFile.setFilePath(filePath);
        memmsWorkOrderFile.setFileName(fileName);
        memmsWorkOrderFile.setCreatedBy((String) ((Map<String, Object>) ThreadLocalUtil.get()).get("corpId"));
        memmsWorkOrderFile.setCreatedDtm(new Date());

        MemmsWorkOrderFile newRecord = workOrderFileRepository.save(memmsWorkOrderFile);

        WOFileInfo woFileInfo = new WOFileInfo();
        woFileInfo.setFileId(newRecord.getId());
        woFileInfo.setFileName(fileName);
        return woFileInfo;
    }

    public void downloadFile(Integer fileId, HttpServletResponse response) throws IOException, GenericException {
        Optional<MemmsWorkOrderFile> workOrderInfo = workOrderFileRepository.findById(fileId);
        String filePath = null;
        if (workOrderInfo.isPresent()) {
            filePath = workOrderInfo.get().getFilePath();
        }
            smbService.downloadFileAsStream(filePath, response);
    }

    public AccessBadge getAccessBadge(AccessBadgeRequest payload) {
      return memmsWorkOrderRepository.findAccessBadgeByStaffIdAndWorkOrderNumber(payload.getStaffId(), payload.getWorkOrderNo());
    }

    public WorkOrderCompletionStatusResponse submitWorkOrderCompletionForm(WorkOrderForm input) throws JsonProcessingException {
        String name = ((HashMap<String, String>) ThreadLocalUtil.get()).get("name");
        Date now = new Date();

        CompletionDetails details = input.getCompletionDetails();
        if (details != null) {
            MemmsWorkOrder workOrder = memmsWorkOrderRepository.findByWorkOrderNumber(details.getWorkOrderNum());
            updateWorkOrderDetails(workOrder, details, name, now, input.getIsSubmit());
            memmsWorkOrderRepository.save(workOrder);

            if(input.getIsSubmit() == 1) {
                MemmsWorkOrderApprovalLog memmsWorkOrderApprovalLog = new MemmsWorkOrderApprovalLog();
                memmsWorkOrderApprovalLog.setWorkOrderNumber(details.getWorkOrderNum());
                memmsWorkOrderApprovalLog.setApprovalAction("SUBMIT");
                memmsWorkOrderApprovalLog.setApprovalRemarks(null);
                memmsWorkOrderApprovalLog.setApprovalBy(name);
                memmsWorkOrderApprovalLog.setApprovalAt(new Date());
                memmsWorkOrderApprovalLogRepository.save(memmsWorkOrderApprovalLog);

            }
        }

        AdditionalInformation additionalInfo = input.getAdditionalInformation();
        if (additionalInfo != null) {
            MemmsWorkOrderAdditionalInfo memmsWorkOrderAdditionalInfo = createAdditionalInfo(details.getWorkOrderNum(), additionalInfo, name, now);
            workOrderAddionalInfoRepository.save(memmsWorkOrderAdditionalInfo);
            updateWorkOrderFiles(additionalInfo.getFileData(), memmsWorkOrderAdditionalInfo.getWorkOrderNumber(), name, now);
        }

        return createCompletionStatusResponse(details);
    }

    private void updateWorkOrderDetails(MemmsWorkOrder workOrder, CompletionDetails details, String name, Date now, int isSubmitIndicator) {
        workOrder.setWorkOrderNumber(details.getWorkOrderNum());
//        workOrder.setWorkOrderType(details.getWorkOrderType());
        if (isSubmitIndicator == 1){
            workOrder.setWorkOrderStatus(Pending_Review.getDisplayValue());
            workOrder.setSyncedEAM("N");
        }
        workOrder.setVendorReferenceNumber(details.getVendorReferenceNo());
        workOrder.setServiceReportReference(details.getServiceReportRef());
        workOrder.setFailureSymptomCode(details.getFailureSymptomCode());
        workOrder.setFailureCauseCode(details.getFailureCauseCode());
        workOrder.setRepairResolutionCode(details.getRepairResolutionCode());
        workOrder.setPmScheduledDateTime(details.getPmScheduleDate());
        workOrder.setAttendanceDateTime(details.getAttendanceDtm());
        workOrder.setEquipReceivedDateTime(details.getEquipmentReceiveDtm());
        workOrder.setPmCompletionDateTime(details.getPmCompletionDtm());
        workOrder.setSparePartCost(details.getSparePartCost());
        workOrder.setLabourCost(details.getLaborCost());
        workOrder.setTechnicianName(details.getTechnicianName());
        workOrder.setWorkOrderCompletedBy(details.getCompletedBy());
        workOrder.setResultAndActionTaken(details.getResultActionTaken());
        workOrder.setDisinfectionStatus(details.getDisinfectionStatus());
        workOrder.setCallReceivedDateTime(details.getCallReceivedDateTime());
        workOrder.setPmNonComplianceReason(details.getPmNonComplianceReason());
        workOrder.setCmReinstatementDateTime(details.getCmReinstatementDateTime());
        workOrder.setEquipmentCondition(details.getEquipmentCondition());
        workOrder.setSparePartDescription(details.getSparePartDescription());
        workOrder.setAdditionalMaterialCost(details.getAdditionalMaterialCost());
        workOrder.setAdditionalLabourCost(details.getAdditionalLaborCost());
        workOrder.setAdditionalMaterialDescription(details.getAdditionalMaterialDescription());


//        workOrder.setWorkOrderCreationDateTime(now);
        workOrder.setWorkOrderCreationBy(name);
        workOrder.setLastUpdateDateTime(now);
        workOrder.setLastUpdatedBy(name);
    }

    private MemmsWorkOrderAdditionalInfo createAdditionalInfo(int workOrderNum, AdditionalInformation additionalInfo, String name, Date now) throws JsonProcessingException {
        MemmsWorkOrderAdditionalInfo memmsWorkOrderAdditionalInfo = workOrderAddionalInfoRepository.findByWorkOrderNumber(workOrderNum);
        if (memmsWorkOrderAdditionalInfo == null) {
            memmsWorkOrderAdditionalInfo = new MemmsWorkOrderAdditionalInfo();
        }
        memmsWorkOrderAdditionalInfo.setWorkOrderNumber(workOrderNum);
        memmsWorkOrderAdditionalInfo.setReplacementRequirement(additionalInfo.getReplacementRequirement());
        memmsWorkOrderAdditionalInfo.setAcknowledgement(additionalInfo.getAcknowledgement());
        memmsWorkOrderAdditionalInfo.setVendorConfirmChecked(additionalInfo.getVendorConfirmChecked());
        memmsWorkOrderAdditionalInfo.setPartsReplacementInfo(new ObjectMapper().writeValueAsString(additionalInfo.getPartsReplacementInfo()));
        memmsWorkOrderAdditionalInfo.setCreatedBy(name);
        memmsWorkOrderAdditionalInfo.setCreatedDtm(now);
        memmsWorkOrderAdditionalInfo.setModifiedBy(name);
        memmsWorkOrderAdditionalInfo.setModifiedDtm(now);
        memmsWorkOrderAdditionalInfo.setWorkOrderFileRemark(additionalInfo.getFileRemarks());
        return memmsWorkOrderAdditionalInfo;
    }

    private void updateWorkOrderFiles(List<FileData> fileDataList, int workOrderNum, String name, Date now) {
        if (fileDataList != null) {
            fileDataList.forEach(fileData -> {
                MemmsWorkOrderFile memmsWorkOrderFile = workOrderFileRepository.findAllByIdAndFileName(fileData.getId(), fileData.getFileName());
                if (memmsWorkOrderFile != null) {
                    memmsWorkOrderFile.setWorkOrderNumber(workOrderNum);
                    memmsWorkOrderFile.setModifiedBy(name);
                    memmsWorkOrderFile.setModifiedDtm(now);
                    workOrderFileRepository.save(memmsWorkOrderFile);
                }
            });
        }
    }

    private WorkOrderCompletionStatusResponse createCompletionStatusResponse(CompletionDetails details) {
        WorkOrderCompletionStatusResponse completionStatusResponse = new WorkOrderCompletionStatusResponse();
        if (details != null) {
            completionStatusResponse.setWork_order(details.getWorkOrderNum());
            completionStatusResponse.setWork_order_status(memmsWorkOrderRepository.findByWorkOrderNumber(details.getWorkOrderNum()).getWorkOrderStatus());
        }
        return completionStatusResponse;
    }

    public WorkOrderForm viewWorkOrderForm(ViewWorkOrderFormRequest viewWorkOrderFormRequest){
        int workOrderNumber = viewWorkOrderFormRequest.getWorkOrderNumber();
        if (viewWorkOrderFormRequest.isMemms()) {
            return viewWorkOrderFormDetails(workOrderNumber, true);
        } else {
            return viewWorkOrderFormDetails(workOrderNumber, false);
        }
    }

    private WorkOrderForm viewWorkOrderFormDetails(int workOrderNumber, boolean isMemms) {

        EamWorkOrder eamWorkOrder = eamWorkOrderRepository.findByWorkOrderNumber(workOrderNumber);
        WorkOrderForm workOrderForm = new WorkOrderForm();
        CompletionDetails completionDetails = new CompletionDetails();
        MaintServInfo maintServInfo;
        AdditionalInformation additionalInformation = new AdditionalInformation();


        if (isMemms) {
            MemmsWorkOrder memmsWorkOrder = memmsWorkOrderRepository.findByWorkOrderNumber(workOrderNumber);

            populateCompletionDetails(completionDetails, memmsWorkOrder);

            maintServInfo = maintServInfoRepository.findFirstByItemCodeAndManufacturerAndBrandAndModel(
                    eamWorkOrder.getItemCode(),
                    eamWorkOrder.getManufacturer(),
                    eamWorkOrder.getBrand(),
                    eamWorkOrder.getModel());

            MemmsWorkOrderAdditionalInfo additionalInfo = workOrderAddionalInfoRepository.findByWorkOrderNumber(workOrderNumber);
            additionalInformation = new AdditionalInformation();
            if (additionalInfo != null) {
                additionalInformation.setAcknowledgement(additionalInfo.getAcknowledgement());
                additionalInformation.setVendorConfirmChecked(additionalInfo.getVendorConfirmChecked());
                additionalInformation.setReplacementRequirement(additionalInfo.getReplacementRequirement());
                additionalInformation.setPartsReplacementInfo(PartsReplacementInfo.convertJsonStringToList(additionalInfo.getPartsReplacementInfo()));
                additionalInformation.setFileRemarks(additionalInfo.getWorkOrderFileRemark());

                List<FileData> fileData = workOrderFileRepository.findByWorkOrderNumber(workOrderNumber)
                        .stream()
                        .map(file -> new FileData(file.getId(), file.getFileName()))
                        .collect(Collectors.toList());
                additionalInformation.setFileData(fileData);
            }
            handleCompletionDate(completionDetails, memmsWorkOrder);
        } else {
            populateCompletionDetails(completionDetails, eamWorkOrder);

            maintServInfo = maintServInfoRepository.findFirstByItemCodeAndManufacturerAndBrandAndModel(
                    eamWorkOrder.getItemCode(),
                    eamWorkOrder.getManufacturer(),
                    eamWorkOrder.getBrand(),
                    eamWorkOrder.getModel());
        }

        workOrderForm.setCompletionDetails(completionDetails);
        workOrderForm.setAdditionalInformation(additionalInformation);
        workOrderForm.setMaintServInfo(maintServInfo);

        return workOrderForm;
    }

    private void handleCompletionDate(CompletionDetails completionDetails, MemmsWorkOrder memmsWorkOrder) {
        List<ServiceEvent> serviceEvents = serviceEventRepository.findAllByWorkOrderNumberOrderByLastSavedDtmDesc(memmsWorkOrder.getWorkOrderNumber()).stream()
                .filter(se -> !Arrays.asList(new String[]{ HA_Info.getDisplayValue(), Supplementary.getDisplayValue()}).contains(se.getSeType()) )
                .collect(Collectors.toList());
        if(!serviceEvents.isEmpty()) {
            ServiceEvent firstSE = serviceEvents.get(serviceEvents.size() - 1); // oldest
            ServiceEvent lastCompleteSE = serviceEvents.stream()
                    .filter( se -> Arrays.asList(new String[]{ CM_Complete.getDisplayValue(), PM_Complete.getDisplayValue()}).contains(se.getServiceStatus()) )
                    .findFirst().orElse(null); // fallback to lastSE if no complete event

            // Equipment Receive Date/Time
            if(firstSE.getSeType().equals(Workshop.getDisplayValue())) {
                completionDetails.setEquipmentReceiveDtm(firstSE.getCollectionTime());
            } else {
                completionDetails.setEquipmentReceiveDtm(firstSE.getSeCheckInDatetime());
            }

            // Attendance Date/Time
            if(firstSE.getSeType().equals(Workshop.getDisplayValue())) {
                completionDetails.setAttendanceDtm(firstSE.getAttendanceTime());
            } else {
                completionDetails.setAttendanceDtm(firstSE.getSeCheckInDatetime());
            }

            if(memmsWorkOrder.getWorkOrderType().equalsIgnoreCase("Corrective")) {
                // Call Received Date/Time
                if(firstSE.getSeType().equals(Workshop.getDisplayValue())) {
                    completionDetails.setCallReceivedDateTime(firstSE.getRequestedTime());
                } else {
                    completionDetails.setCallReceivedDateTime(firstSE.getSeCheckInDatetime());
                }
                // CM Reinstatement Date/Time
                if(lastCompleteSE.getSeType().equals(Workshop.getDisplayValue())) {
                    completionDetails.setCmReinstatementDateTime(lastCompleteSE.getReturnTime());
                } else {
                    completionDetails.setCmReinstatementDateTime(lastCompleteSE.getSeCheckOutDatetime() != null ? lastCompleteSE.getSeCheckOutDatetime() : null);
                }
            } else {
                // PM Completion Date/Time
                if(lastCompleteSE.getSeType().equals(Workshop.getDisplayValue())) {
                    completionDetails.setPmCompletionDtm(lastCompleteSE.getReturnTime());
                } else {
                    completionDetails.setPmCompletionDtm(lastCompleteSE.getSeCheckOutDatetime() != null ? lastCompleteSE.getSeCheckOutDatetime() : null);
                }
            }
        }
    }

    private void populateCompletionDetails(CompletionDetails completionDetails, Object workOrder) {
        if (workOrder instanceof MemmsWorkOrder) {
            MemmsWorkOrder memmsWorkOrder = (MemmsWorkOrder) workOrder;
            completionDetails.setWorkOrderNum(memmsWorkOrder.getWorkOrderNumber());
            completionDetails.setWorkOrderType(memmsWorkOrder.getWorkOrderType());
            completionDetails.setVendorReferenceNo(memmsWorkOrder.getVendorReferenceNumber());
            completionDetails.setServiceReportRef(memmsWorkOrder.getServiceReportReference());
            completionDetails.setFailureSymptomCode(memmsWorkOrder.getFailureSymptomCode());
            completionDetails.setFailureCauseCode(memmsWorkOrder.getFailureCauseCode());
            completionDetails.setRepairResolutionCode(memmsWorkOrder.getRepairResolutionCode());
            completionDetails.setPmScheduleDate(memmsWorkOrder.getPmScheduledDateTime());
            completionDetails.setAttendanceDtm(memmsWorkOrder.getAttendanceDateTime());
            completionDetails.setEquipmentReceiveDtm(memmsWorkOrder.getEquipReceivedDateTime());
            completionDetails.setPmCompletionDtm(memmsWorkOrder.getPmCompletionDateTime());
            completionDetails.setSparePartCost(memmsWorkOrder.getSparePartCost());
            completionDetails.setLaborCost(memmsWorkOrder.getLabourCost());
            completionDetails.setTechnicianName(memmsWorkOrder.getTechnicianName());
            completionDetails.setCompletedBy(memmsWorkOrder.getWorkOrderCompletedBy());
            completionDetails.setResultActionTaken(memmsWorkOrder.getResultAndActionTaken());
            completionDetails.setDisinfectionStatus(memmsWorkOrder.getDisinfectionStatus());
            completionDetails.setCallReceivedDateTime(memmsWorkOrder.getCallReceivedDateTime());
            completionDetails.setPmNonComplianceReason(memmsWorkOrder.getPmNonComplianceReason());
            completionDetails.setCmReinstatementDateTime(memmsWorkOrder.getCmReinstatementDateTime());
            completionDetails.setEquipmentCondition(memmsWorkOrder.getEquipmentCondition());
            completionDetails.setSparePartDescription(memmsWorkOrder.getSparePartDescription());
            completionDetails.setAdditionalMaterialCost(memmsWorkOrder.getAdditionalMaterialCost());
            completionDetails.setAdditionalLaborCost(memmsWorkOrder.getAdditionalLabourCost());
            completionDetails.setAdditionalMaterialDescription(memmsWorkOrder.getAdditionalMaterialDescription());
            completionDetails.setCmBreakdownDateTime(memmsWorkOrder.getCmBreakdownDateTime());
        } else if (workOrder instanceof EamWorkOrder) {
            EamWorkOrder eamWorkOrder = (EamWorkOrder) workOrder;
            completionDetails.setWorkOrderNum(eamWorkOrder.getWorkOrderNumber());
            completionDetails.setWorkOrderType(eamWorkOrder.getWorkOrderType());
            completionDetails.setVendorReferenceNo(eamWorkOrder.getVendorReferenceNumber());
            completionDetails.setServiceReportRef(eamWorkOrder.getServiceReportReference());
            completionDetails.setFailureSymptomCode(eamWorkOrder.getFailureSymptomCode());
            completionDetails.setFailureCauseCode(eamWorkOrder.getFailureCauseCode());
            completionDetails.setRepairResolutionCode(eamWorkOrder.getRepairResolutionCode());
            completionDetails.setPmScheduleDate(eamWorkOrder.getPmScheduledDateTime());
            completionDetails.setAttendanceDtm(eamWorkOrder.getAttendanceDateTime());
            completionDetails.setEquipmentReceiveDtm(eamWorkOrder.getEquipReceivedDateTime());
            completionDetails.setPmCompletionDtm(eamWorkOrder.getPmCompletionDateTime());
            completionDetails.setSparePartCost(eamWorkOrder.getSparePartCost());
            completionDetails.setLaborCost(eamWorkOrder.getLabourCost());
            completionDetails.setTechnicianName(eamWorkOrder.getTechnicianName());
            completionDetails.setCompletedBy(eamWorkOrder.getWorkOrderCompletedBy());
            completionDetails.setResultActionTaken(eamWorkOrder.getResultAndActionTaken());
            completionDetails.setDisinfectionStatus(eamWorkOrder.getDisinfectionStatus());
            completionDetails.setCallReceivedDateTime(eamWorkOrder.getCallReceivedDateTime());
            completionDetails.setPmNonComplianceReason(eamWorkOrder.getPmNonComplianceReason());
            completionDetails.setCmReinstatementDateTime(eamWorkOrder.getCmReinstatementDateTime());
            completionDetails.setEquipmentCondition(eamWorkOrder.getEquipmentCondition());
            completionDetails.setSparePartDescription(eamWorkOrder.getSparePartDescription());
            completionDetails.setAdditionalMaterialCost(eamWorkOrder.getAdditionalMaterialCost());
            completionDetails.setAdditionalLaborCost(eamWorkOrder.getAdditionalLabourCost());
            completionDetails.setAdditionalMaterialDescription(eamWorkOrder.getAdditionalMaterialDescription());
            completionDetails.setCmBreakdownDateTime(eamWorkOrder.getCmBreakdownDateTime());
        }
    }

    public WorkOrderInfo getWorkOrderInfo(WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        WorkOrderInfo memmsWorkOrder = memmsWorkOrderRepository.findWorkOrderInfoByWorkOrderNumber(workOrderNumberReq.getWorkOrderNumber());
        if (memmsWorkOrder == null) {
            log.error("MemmsWorkOrder not found for workOrderNumber: " + workOrderNumberReq.getWorkOrderNumber());
            throw new GenericException("MemmsWorkOrder not found for workOrderNumber: " + workOrderNumberReq.getWorkOrderNumber());
        }

//        WorkOrderInfo workOrderInfo = new WorkOrderInfo();
//        workOrderInfo.setWorkOrderNumber(memmsWorkOrder.getWorkOrderNumber());
//        workOrderInfo.setWorkOrderType(memmsWorkOrder.getWorkOrderType());
//        workOrderInfo.setAssetNo(memmsWorkOrder.getAssetNumber());
//        workOrderInfo.setWorkOrderStatus(WorkOrderStatus.getPositionByName(memmsWorkOrder.getWorkOrderStatus()));
//        workOrderInfo.setMaintenanceBody(memmsWorkOrder.getMaintenanceBody());
//
//        AssetDetails assetDetails = new AssetDetails();
//        assetDetails.setSerialNo(memmsWorkOrder.getSerialNumber());
//        assetDetails.setHospital(memmsWorkOrder.getHospitalCode());
//        assetDetails.setLocation(memmsWorkOrder.getLocationCode());
//        assetDetails.setAssetDescription(memmsWorkOrder.getAssetDescription());
//        assetDetails.setModel(memmsWorkOrder.getModel());
//        assetDetails.setBrand(memmsWorkOrder.getBrand());
//        assetDetails.setManufacturer(memmsWorkOrder.getManufacturer());
//
//        workOrderInfo.setAssetDetails(assetDetails);
        log.info(memmsWorkOrder.toString());

//        workOrderInfo.setAssetDetails(assetDetails);
//        log.info(workOrderInfo.toString());

        return memmsWorkOrder;
    }



    public List<WorkOrderInfo> getWorkOrderInfoList(MaintenanceBodyReq maintenanceBodyReq) throws GenericException {
        List<WorkOrderInfo> memmsWorkOrders = memmsWorkOrderRepository.findByMaintenanceBody(maintenanceBodyReq.getMaintenanceBody());
        if (memmsWorkOrders == null || memmsWorkOrders.isEmpty()) {
            log.error("MemmsWorkOrders not found for vendorCode: " + maintenanceBodyReq.getMaintenanceBody());
            throw new GenericException("MemmsWorkOrders not found for vendorCode: " + maintenanceBodyReq.getMaintenanceBody());
        }

        return memmsWorkOrders;
    }

    public WorkOrderFilterResponse getFilteredWorkOrderInfoList(WorkOrderFilter filter) throws GenericException {
        return CommonUtil.findByFilter(serviceEventRepository, entityManager, filter, false);
    }

    public Map<String, Long> getFilteredWorkOrderCount(WorkOrderFilter filter) throws GenericException {
        return CommonUtil.findByFilterCount(serviceEventRepository, entityManager, filter, false);
    }

//    public Map<String, Object> parseFilter(WorkOrderFilter filter, boolean isEamWorkOrder) {
//        Map<String, Object> parsedFilter = new HashMap<>();
//
//        Integer workOrderNo = "all".equals(filter.getWorkOrderNo()) || (!StringUtils.hasLength(filter.getWorkOrderNo())) ? null : Integer.valueOf(filter.getWorkOrderNo());
//        String workOrderType = "all".equals(filter.getWorkOrderType()) || (!StringUtils.hasLength(filter.getWorkOrderType())) ? null : filter.getWorkOrderType();
//        List<String> workOrderStatus = null;
//        if(isEamWorkOrder)
//            workOrderStatus = "all".equals(filter.getWorkOrderStatus()) || (!StringUtils.hasLength(filter.getWorkOrderStatus())) ? null : EamWorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getWorkOrderStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList()));
//        else
//            workOrderStatus  = "all".equals(filter.getWorkOrderStatus()) || (!StringUtils.hasLength(filter.getWorkOrderStatus())) ? null : WorkOrderStatus.getArrayByPosition(Arrays.stream(filter.getWorkOrderStatus().split(",")).map(Integer::valueOf).collect(Collectors.toList()));
//
//        String maintenanceBody = "all".equals(filter.getMaintenanceBody()) || (!StringUtils.hasLength(filter.getMaintenanceBody())) ? null : filter.getMaintenanceBody();
//        Date startDate = "all".equals(filter.getLastUpdateDateTimeStart()) || (!StringUtils.hasLength(filter.getLastUpdateDateTimeStart())) ? null : parseDate(filter.getLastUpdateDateTimeStart());
//        Date endDate = "all".equals(filter.getLastUpdateDateTimeEnd()) || (!StringUtils.hasLength(filter.getLastUpdateDateTimeEnd())) ? null : Date.from(parseDate(filter.getLastUpdateDateTimeEnd()).toInstant().plusSeconds(86399));
//        String hospital = "all".equals(filter.getHospitalCode()) || (!StringUtils.hasLength(filter.getHospitalCode())) ? null : filter.getHospitalCode();
//        String aseetNumber = "all".equals(filter.getAssetNumber()) || (!StringUtils.hasLength(filter.getAssetNumber())) ? null : filter.getAssetNumber();
//        String locationCode = "all".equals(filter.getLocationCode()) || (!StringUtils.hasLength(filter.getLocationCode())) ? null : filter.getLocationCode();
//        String equipmentStatus = "all".equals(filter.getEquipmentStatus()) || (!StringUtils.hasLength(filter.getEquipmentStatus())) ? null : filter.getEquipmentStatus();
//        String mbm = "all".equals(filter.getEquipmentStatus()) || (!StringUtils.hasLength(filter.getEquipmentStatus())) ? null : filter.getEquipmentStatus();
//        parsedFilter.put("workOrderNo", workOrderNo);
//        parsedFilter.put("workOrderType", workOrderType);
//        parsedFilter.put("workOrderStatus", workOrderStatus);
//        parsedFilter.put("maintenanceBody", maintenanceBody);
//        parsedFilter.put("startDate", startDate);
//        parsedFilter.put("endDate", endDate);
//        parsedFilter.put("hospital", hospital);
//
//        return parsedFilter;
//    }

    private Date parseDate(String dateStr) {
        if ("all".equals(dateStr)) return null;
        try {
            return new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH).parse(dateStr);
        } catch (ParseException e) {
            log.error("Error parsing receipt date: " + dateStr, e);
            return null;
        }
    }

    private WorkOrderInfo createWorkOrderInfo(MemmsWorkOrder memmsWorkOrder) {
        if (memmsWorkOrder == null) {
            return null;
        }

        WorkOrderInfo workOrderInfo = new WorkOrderInfo();
        workOrderInfo.setWorkOrderNumber(memmsWorkOrder.getWorkOrderNumber());
        workOrderInfo.setWorkOrderType(memmsWorkOrder.getWorkOrderType());
        workOrderInfo.setAssetNo(memmsWorkOrder.getAssetNumber());
        workOrderInfo.setWorkOrderStatus(WorkOrderStatus.getPositionByName(memmsWorkOrder.getWorkOrderStatus()));
        workOrderInfo.setMaintenanceBody(memmsWorkOrder.getMaintenanceBody());

        AssetDetails assetDetails = new AssetDetails();
        assetDetails.setSerialNo(memmsWorkOrder.getSerialNumber());
        assetDetails.setAssetDescription(memmsWorkOrder.getAssetDescription());
        assetDetails.setLocation(memmsWorkOrder.getLocationCode());
        assetDetails.setModel(memmsWorkOrder.getModel());
        assetDetails.setBrand(memmsWorkOrder.getBrand());
        assetDetails.setHospital(memmsWorkOrder.getHospitalCode());
        assetDetails.setManufacturer(memmsWorkOrder.getManufacturer());
        workOrderInfo.setAssetDetails(assetDetails);

        return workOrderInfo;
    }

    @Transactional
    public void insertWorkOrderApprovalRemarks(ActionConfirmationRequest actionConfirmationRequest, String action) {
        MemmsWorkOrderApprovalLog approvalLog = new MemmsWorkOrderApprovalLog();
        approvalLog.setApprovalAction(action);
        approvalLog.setApprovalRemarks(actionConfirmationRequest.getRemarks());
        approvalLog.setWorkOrderNumber(actionConfirmationRequest.getWorkOrderNumber());
        approvalLog.setApprovalAt(new Date());
        approvalLog.setApprovalBy(((HashMap<String, String>) ThreadLocalUtil.get()).get("corpId"));
        workOrderApprovalLogRepository.save(approvalLog);
    }

    public WorkOrderCompletionStatusResponse actionApprove(ActionConfirmationRequest actionConfirmationRequest) throws GenericException {
        String name = ((HashMap<String, String>) ThreadLocalUtil.get()).get("name");
        Date now = new Date();

        // Retrieve the work order by its number
        MemmsWorkOrder workOrder = memmsWorkOrderRepository.findByWorkOrderNumber(actionConfirmationRequest.getWorkOrderNumber());
        if (workOrder == null) {
            throw new GenericException("Work order not found");
        }

        MaintVendor maintVendor = maintVendorService.getMaintVendorInfoByName(workOrder.getMaintenanceBody());
        if (maintVendor != null && "YES".equalsIgnoreCase(maintVendor.getVendorGs1())) {
            workOrder.setEAMCompleted("Y");
        }
        // Update work order status and remarks
        workOrder.setWorkOrderStatus("Reviewed");
        workOrder.setSyncedEAM("N");
        workOrder.setRemarkForAdmin(actionConfirmationRequest.getRemarks());
        workOrder.setLastUpdateDateTime(now);
        workOrder.setLastUpdatedBy(name);
        workOrder.setWorkOrderCompletedBy(workOrder.getWorkOrderCompletedBy().concat(" (Reviewed By BESS)"));
        memmsWorkOrderRepository.save(workOrder);

        insertWorkOrderApprovalRemarks(actionConfirmationRequest, "APPROVE");
        // Prepare and return the response
        return new WorkOrderCompletionStatusResponse(workOrder.getWorkOrderNumber(), workOrder.getWorkOrderStatus());
    }

    public WorkOrderCompletionStatusResponse actionReturn(ActionConfirmationRequest actionConfirmationRequest) throws GenericException {
        String name = ((HashMap<String, String>) ThreadLocalUtil.get()).get("name");
        Date now = new Date();

        // Retrieve the work order by its number
        MemmsWorkOrder workOrder = memmsWorkOrderRepository.findByWorkOrderNumber(actionConfirmationRequest.getWorkOrderNumber());
        if (workOrder == null) {
            throw new GenericException("Work order not found");
        }

        // Update work order status and remarks
        workOrder.setWorkOrderStatus(Pending_Resubmit.getDisplayValue());
        workOrder.setSyncedEAM("N");
        workOrder.setRemarkForAdmin(actionConfirmationRequest.getRemarks());
        workOrder.setLastUpdateDateTime(now);
        workOrder.setLastUpdatedBy(name);
        memmsWorkOrderRepository.save(workOrder);

        insertWorkOrderApprovalRemarks(actionConfirmationRequest, "RETURN");
        // Prepare and return the response
        return new WorkOrderCompletionStatusResponse(workOrder.getWorkOrderNumber(), workOrder.getWorkOrderStatus());
    }

    public List<MemmsWorkOrderApprovalLog> getApprovalLogRecord(int workOrderNumber) {
        return workOrderApprovalLogRepository.findByWorkOrderNumberOrderByApprovalAtDesc(workOrderNumber);
    }

    @Transactional(rollbackOn = Exception.class)
    public void deleteFile(int fileId) throws GenericException {
        Optional<MemmsWorkOrderFile> fileOpt = workOrderFileRepository.findById(fileId);
        if (fileOpt.isPresent()) {
            MemmsWorkOrderFile file = fileOpt.get();
            workOrderFileRepository.delete(file);
            smbService.deleteFile(file.getFilePath());
        }
    }

    public List<MultipleCheckoutInformationResponse> getMultipleCheckoutInformation(List<MultipleCheckoutInformationRequest> multipleCheckoutInformationRequest){
        List<MultipleCheckoutInformationResponse> responses = new ArrayList<>();

        for (MultipleCheckoutInformationRequest request : multipleCheckoutInformationRequest) {
            List<Integer> seNums = Collections.singletonList(request.getSeNum());

            List<ServiceEvent> results = serviceEventRepository.findMultipleCheckoutInformation(seNums, Checked_Out.getDisplayValue());

            for (ServiceEvent result : results) {
                result.setSeStatus(SeStatus.getPositionByName(result.getSeStatus()));
                result.setServiceStatus(ServiceStatus.getPositionByName(result.getServiceStatus()));
                result.setFollowUpActions(FollowUpActions.getPositionByName(result.getFollowUpActions()));
                result.setNextFollowUpDetails(NextFollowUpDetails.getPositionByName(result.getNextFollowUpDetails()));

                MemmsWorkOrder workOrder = memmsWorkOrderRepository.findByWorkOrderNumber(result.getWorkOrderNumber());

                MemmsEquipment equipment = memmsEquipmentRepository.findByAssetNumber(workOrder.getAssetNumber());
                equipment.setEquipmentStatus(EquipmentStatus.getPositionByName(equipment.getEquipmentStatus()));

                List<ServiceEventFile> serviceEventFiles = serviceEventFileRepository.getServiceEventFileByVisitCode(String.valueOf(result.getSeNum()));
                Boolean haveFile = !serviceEventFiles.isEmpty();

                MultipleCheckoutInformationResponse response = new MultipleCheckoutInformationResponse(workOrder, result, equipment, serviceEventFiles, haveFile);
                responses.add(response);
            }
        }
        return responses;
    }

    /**
     * Retrieves workshop work order information based on the provided request.
     *
     * This method performs the following steps:
     * 1. Retrieves equipment details using the asset number from the request.
     * 2. Populates asset details into the response object.
     * 3. Finds the MBM record associated with the equipment and sets its ID in the response.
     * 4. Counts related documents in the database and includes the count in the response.
     * 5. Retrieves work orders associated with the asset number.
     * 6. Filters and processes service events based on their status (Await_Collect or Await_Return).
     *    - If Await_Collect events are found, groups them by maintenance body and sets the type to "Confirm Collect".
     *    - If no Await_Collect events are found, processes Await_Return events and sets the type to "Confirm Return".
     * 7. Groups the maintenance information and sets it in the response.
     *
     * @param collectReturnRequest The request object containing the asset number and other details.
     * @return A `WorkshopWOList` object containing the workshop work order information.
     * @throws GenericException If equipment, MBM record, or work orders are not found, or if required data is missing.
     */
    public WorkshopWOList getWorkshopWorkOrderInfo(CollectReturnRequest collectReturnRequest) throws GenericException {
        WorkshopWOList workshopWOList = new WorkshopWOList();

        // Step 1: Retrieve MemmsEquipment by assetNumber
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(collectReturnRequest.getAssetNumber());
        if (memmsEquipment == null) {
            throw new GenericException("Equipment not found for asset number: " + collectReturnRequest.getAssetNumber());
        }

        // Step 2: Populate AssetDetails
        WorkshopWOList.AssetDetails assetDetails = new WorkshopWOList.AssetDetails();
        assetDetails.setEquipmentStatus(EquipmentStatus.getPositionByName(memmsEquipment.getEquipmentStatus()));
        assetDetails.setCollectedBy(memmsEquipment.getEquipmentCollectedBy());
        assetDetails.setSerialNo(memmsEquipment.getSerialNumber());
        assetDetails.setHospital(memmsEquipment.getHospitalCode());
        assetDetails.setLocation(memmsEquipment.getLocationCode());
        assetDetails.setManufacturer(memmsEquipment.getManufacturer());
        assetDetails.setAssetNumber(memmsEquipment.getAssetNumber());
        assetDetails.setAssetDescription(memmsEquipment.getAssetDescription());
        assetDetails.setAssetOwner(memmsEquipment.getAssetOwner());
        assetDetails.setAssetDepartment(memmsEquipment.getAssetOwner());
        assetDetails.setAssetContractor(memmsEquipment.getMaintBody());
        assetDetails.setModel(memmsEquipment.getModel());
        assetDetails.setBrand(memmsEquipment.getBrand());
        assetDetails.setClusterCode(memmsEquipment.getClusterCode());
        assetDetails.setMaintContractNumber(memmsEquipment.getMaintContractNumber());
        assetDetails.setMaintBody(memmsEquipment.getMaintBody());
        assetDetails.setMaintJointDate(memmsEquipment.getMaintJointDate());
        assetDetails.setMaintExpiryDate(memmsEquipment.getMaintExpiryDate());
        assetDetails.setResponseTime(memmsEquipment.getResponseTime());
        assetDetails.setMaxRepairTime(memmsEquipment.getMaxRepairTime());
        assetDetails.setLastPmDate(memmsEquipment.getLastPmDate());
        assetDetails.setMaintContractPerson(memmsEquipment.getMaintContractPerson());
        assetDetails.setMaintContractEmail(memmsEquipment.getMaintContractEmail());
        assetDetails.setMaintContractPhone(memmsEquipment.getMaintContractPhone());
        assetDetails.setDob(memmsEquipment.getDOB());
        workshopWOList.setAssetDetails(assetDetails);


        // Step 3: Find MBM record using item_code, manufacturer, brand, and model
        MBM mbmInfo = mbmRepository.findFirstByItemCodeAndManufacturerAndBrandAndModelAndActiveEquipmentGreaterThan(
                memmsEquipment.getItemCode(),
                memmsEquipment.getManufacturer(),
                memmsEquipment.getBrand(),
                memmsEquipment.getModel(),
                0 // Check if active_equipment is active
        );
        if (mbmInfo != null){
            workshopWOList.setMbmId(mbmInfo.getId());
            // Step 4: Count documents in the document database related to the MBM ID
            int documentCount = documentRepository.countByMbmId(mbmInfo.getId());
            workshopWOList.setManualLibraryRecords(documentCount);
        }

        //------------------------------------------------------------------------------------------------------------

        // Step 5: Retrieve work orders by asset number
        List<MemmsWorkOrder> workOrders = memmsWorkOrderRepository.findByAssetNumber(collectReturnRequest.getAssetNumber());
        if (workOrders.isEmpty()) {
            throw new GenericException("No work orders found for asset number: " + collectReturnRequest.getAssetNumber());
        }

        // Step 6: Filter service events and group by maintenanceBody
        Map<String, WorkshopWOList.Maintenance> maintenanceMap = new HashMap<>();

        // Step 6.1: Fetch all relevant service events in a single query for both statuses
        List<Integer> workOrderNumbers = workOrders.stream()
                .map(MemmsWorkOrder::getWorkOrderNumber)
                .collect(Collectors.toList());

        List<ServiceEvent> serviceEvents = serviceEventRepository.findByWorkOrderNumbersAndSeStatusesAndSeType(
                workOrderNumbers, Arrays.asList(Await_Collect.getDisplayValue(), Await_Return.getDisplayValue()), "Workshop");

        // Step 6.2: Process Await_Collect events
        List<ServiceEvent> awaitCollectEvents = serviceEvents.stream()
                .filter(se -> Await_Collect.getDisplayValue().equals(se.getSeStatus()))
                .collect(Collectors.toList());

        if (!awaitCollectEvents.isEmpty()) {
            workshopWOList.setType("Confirm Collect");
            for (ServiceEvent serviceEvent : awaitCollectEvents) {
                MemmsWorkOrder workOrder = workOrders.stream()
                        .filter(wo -> Objects.equals(wo.getWorkOrderNumber(), serviceEvent.getWorkOrderNumber()))
                        .findFirst()
                        .orElse(null);

                if (workOrder != null) {
                    maintenanceMap.computeIfAbsent(workOrder.getMaintenanceBody(), key -> new WorkshopWOList.Maintenance(key, new ArrayList<>()))
                            .getWorkOrderInfoList()
                            .add(new WorkshopWOList.WorkOrderInfo(
                                    workOrder.getWorkOrderNumber(),
                                    serviceEvent.getSeNum(),
                                    workOrder.getWorkOrderType(),
                                    WorkOrderStatus.getPositionByName(workOrder.getWorkOrderStatus()),
                                    workOrder.getWorkOrderDescription(),
                                    workOrder.getMaintenanceBody(),
                                    serviceEvent.getScheduledCollectedDate(),
                                    convertToRecord(serviceEvent)
                            ));
                }
            }
        }

         // Step 6.3: Process Await_Return events if no Await_Collect events were found
        if (maintenanceMap.isEmpty()) {
            String equipmentCollectedBy = memmsEquipment.getEquipmentCollectedBy();

            if(equipmentCollectedBy!=null){
            workOrderNumbers = serviceEventRepository.findWorkOrderNumbersByMaintenanceBodyAndSeStatus(
                    equipmentCollectedBy, Await_Return.getDisplayValue()
            );

            workshopWOList.setType("Confirm Return");
            for (Integer workOrderNumber : workOrderNumbers) {
                MemmsWorkOrder workOrder = workOrders.stream()
                        .filter(wo -> Objects.equals(wo.getWorkOrderNumber(), workOrderNumber))
                        .findFirst()
                        .orElse(null);

                ServiceEvent serviceEvent = serviceEvents.stream()
                        .filter(se -> Objects.equals(se.getWorkOrderNumber(), workOrderNumber))
                        .findFirst()
                        .orElse(null);

                if (workOrder != null && serviceEvent != null) {
                    maintenanceMap.computeIfAbsent(workOrder.getMaintenanceBody(), key -> new WorkshopWOList.Maintenance(key, new ArrayList<>()))
                            .getWorkOrderInfoList()
                            .add(new WorkshopWOList.WorkOrderInfo(
                                    workOrder.getWorkOrderNumber(),
                                    serviceEvent.getSeNum(),
                                    workOrder.getWorkOrderType(),
                                    WorkOrderStatus.getPositionByName(workOrder.getWorkOrderStatus()),
                                    workOrder.getWorkOrderDescription(),
                                    workOrder.getMaintenanceBody(),
                                    serviceEvent.getScheduledCollectedDate(),
                                    convertToRecord(serviceEvent)
                            ));
                }
            }
        }
        }

        // Step 6.4: Set type to null if no events were processed
        if (maintenanceMap.isEmpty()) {
            workshopWOList.setType(null);
        }
        // Step 7: Set the grouped maintenance list
        workshopWOList.setMaintenanceList(new ArrayList<>(maintenanceMap.values()));

        return workshopWOList;
    }

    //TODO
    public Boolean confirmCollectCheck(Integer assetNumber) {
        // 1. Find all work order numbers for the asset
        List<Integer> workOrderNumbers = memmsWorkOrderRepository.findWorkOrderNumberByAssetNumberAndWorkOrderStatus(assetNumber, Attended.getDisplayValue());

        // 2. Check for ServiceEvent with seType "On Site" and seStatus "Checked In"
        // Assuming seType and seStatus are stored as display values
        boolean exists = serviceEventRepository.existsByWorkOrderNumberInAndSeTypeAndSeStatus(
                workOrderNumbers,
                SeType.On_Site.getDisplayValue(),
                SeStatus.Checked_In.getDisplayValue()
        );
        return exists;
    }

    /**
     * Retrieves a list of workshop work orders for collection or return based on the provided request.
     *
     * This method performs the following steps:
     * 1. Retrieves equipment details using the asset number from the request.
     * 2. Populates asset details into the response object.
     * 3. Finds the MBM record associated with the equipment and sets its ID in the response.
     * 4. Counts related documents in the database and includes the count in the response.
     * 5. Retrieves work orders associated with the asset number and contractor.
     * 6. Filters and processes service events based on their type (Collect or In Progress).
     *    - Groups the service events by maintenance body and adds them to the response.
     * 7. Sets the type of operation (Confirm Collect or Confirm Return) in the response.
     *
     * @param collectReturnRequest The request object containing the asset number, contractor, and type of operation.
     * @return A `WorkshopWOList` object containing the workshop work order information.
     * @throws GenericException If equipment, MBM record, or work orders are not found, or if required data is missing.
     */
    public WorkshopWOList getWorkshopWorkOrderInfoList(CollectReturnRequest collectReturnRequest) throws GenericException {
        WorkshopWOList workshopWOList = new WorkshopWOList();

        if(confirmCollectCheck(collectReturnRequest.getAssetNumber())){
            throw new GenericException("There are ongoing service event(s) for the asset number: " + collectReturnRequest.getAssetNumber() + ". Please complete it before proceeding.");
        }

        // Step 1: Retrieve MemmsEquipment by assetNumber
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(collectReturnRequest.getAssetNumber());
        if (memmsEquipment == null) {
            throw new GenericException("Equipment not found for asset number: " + collectReturnRequest.getAssetNumber());
        }

        // Step 2: Populate AssetDetails
        WorkshopWOList.AssetDetails assetDetails = new WorkshopWOList.AssetDetails();
        assetDetails.setEquipmentStatus(EquipmentStatus.getPositionByName(memmsEquipment.getEquipmentStatus()));
        assetDetails.setCollectedBy(memmsEquipment.getEquipmentCollectedBy());
        assetDetails.setSerialNo(memmsEquipment.getSerialNumber());
        assetDetails.setHospital(memmsEquipment.getHospitalCode());
        assetDetails.setLocation(memmsEquipment.getLocationCode());
        assetDetails.setManufacturer(memmsEquipment.getManufacturer());
        assetDetails.setAssetNumber(memmsEquipment.getAssetNumber());
        assetDetails.setAssetDescription(memmsEquipment.getAssetDescription());
        assetDetails.setAssetOwner(memmsEquipment.getAssetOwner());
        assetDetails.setAssetDepartment(memmsEquipment.getAssetOwner());
        assetDetails.setAssetContractor(memmsEquipment.getMaintBody());
        assetDetails.setModel(memmsEquipment.getModel());
        assetDetails.setBrand(memmsEquipment.getBrand());
        assetDetails.setClusterCode(memmsEquipment.getClusterCode());
        assetDetails.setMaintContractNumber(memmsEquipment.getMaintContractNumber());
        assetDetails.setMaintBody(memmsEquipment.getMaintBody());
        assetDetails.setMaintJointDate(memmsEquipment.getMaintJointDate());
        assetDetails.setMaintExpiryDate(memmsEquipment.getMaintExpiryDate());
        assetDetails.setResponseTime(memmsEquipment.getResponseTime());
        assetDetails.setMaxRepairTime(memmsEquipment.getMaxRepairTime());
        assetDetails.setLastPmDate(memmsEquipment.getLastPmDate());
        assetDetails.setMaintContractPerson(memmsEquipment.getMaintContractPerson());
        assetDetails.setMaintContractEmail(memmsEquipment.getMaintContractEmail());
        assetDetails.setMaintContractPhone(memmsEquipment.getMaintContractPhone());
        assetDetails.setDob(memmsEquipment.getDOB());
        workshopWOList.setAssetDetails(assetDetails);

        // Step 3: Find MBM record using item_code, manufacturer, brand, and model
        MBM mbmInfo = mbmRepository.findFirstByItemCodeAndManufacturerAndBrandAndModelAndActiveEquipmentGreaterThan(
                memmsEquipment.getItemCode(),
                memmsEquipment.getManufacturer(),
                memmsEquipment.getBrand(),
                memmsEquipment.getModel(),
                0 // Check if active_equipment is 1
        );
        if (mbmInfo == null) {
            throw new GenericException("MBM record not found for the given equipment details.");
        }
        workshopWOList.setMbmId(mbmInfo.getId());

        // Step 4: Count documents in the document database related to the MBM ID
        int documentCount = documentRepository.countByMbmId(mbmInfo.getId());
        workshopWOList.setManualLibraryRecords(documentCount);

        //------------------------------------------------------------------------------------------------------------

        // Step 5: Retrieve work orders by asset number and contractor
        List<MemmsWorkOrder> workOrders = memmsWorkOrderRepository.findByAssetNumberAndMaintenanceBody(
                collectReturnRequest.getAssetNumber(), collectReturnRequest.getContractor());
        if (workOrders.isEmpty()) {
            throw new GenericException("No work orders found for asset number: " + collectReturnRequest.getAssetNumber() +
                    " and contractor: " + collectReturnRequest.getContractor());
        }

        // Step 6: Filter service events based on type and group by maintenanceBody
        Map<String, WorkshopWOList.Maintenance> maintenanceMap = new HashMap<>();
        String seStatus = "Collect".equalsIgnoreCase(collectReturnRequest.getType()) ? Await_Collect.getDisplayValue() : In_Progress.getDisplayValue();

        // Step 6.1: Fetch all relevant service events in a single query
        List<Integer> workOrderNumbers = workOrders.stream()
                .map(MemmsWorkOrder::getWorkOrderNumber)
                .collect(Collectors.toList());

        List<ServiceEvent> serviceEvents = serviceEventRepository.findByWorkOrderNumbersAndSeStatusesAndSeType(
                workOrderNumbers, Collections.singletonList(seStatus), "Workshop");

        // Step 6.2: Process service events
        for (ServiceEvent serviceEvent : serviceEvents) {
            MemmsWorkOrder workOrder = workOrders.stream()
                    .filter(wo -> Objects.equals(wo.getWorkOrderNumber(), serviceEvent.getWorkOrderNumber()))
                    .findFirst()
                    .orElse(null);

            if (workOrder != null) {
                maintenanceMap.computeIfAbsent(workOrder.getMaintenanceBody(), key -> new WorkshopWOList.Maintenance(key, new ArrayList<>()))
                        .getWorkOrderInfoList()
                        .add(new WorkshopWOList.WorkOrderInfo(
                                workOrder.getWorkOrderNumber(),
                                serviceEvent.getSeNum(),
                                workOrder.getWorkOrderType(),
                                WorkOrderStatus.getPositionByName(workOrder.getWorkOrderStatus()),
                                workOrder.getWorkOrderDescription(),
                                workOrder.getMaintenanceBody(),
                                serviceEvent.getScheduledCollectedDate(),
                                convertToRecord(serviceEvent)
                        ));
            }
        }

        // Step 7: Set the grouped maintenance list and type
        workshopWOList.setType("Collect".equalsIgnoreCase(collectReturnRequest.getType()) ? "Confirm Collect" : "Confirm Return");
        workshopWOList.setMaintenanceList(new ArrayList<>(maintenanceMap.values()));

        return workshopWOList;
    }

    /**
     * Confirms the collection or return of workshop work orders.
     *
     * This method processes the request to confirm the collection or return of workshop work orders.
     * It performs the following steps:
     * 1. Retrieves the equipment details using the asset number from the request.
     *    - Updates the equipment's collected-by information and saves it to the database.
     * 2. Populates the asset details into the response object.
     * 3. Finds the MBM record associated with the equipment and sets its ID in the response.
     * 4. Counts related documents in the database and includes the count in the response.
     * 5. Retrieves work orders associated with the asset number and contractor.
     *    - Throws an exception if no work orders are found.
     * 6. Filters and processes service events based on the type (Collect or In Progress).
     *    - Updates the status of the service events to "Collected" and saves the changes.
     *    - Groups the service events by maintenance body and adds them to the response.
     * 7. Sets the type of operation (Confirm Collect or Confirm Return) in the response.
     *
     * @param collectReturnRequest The request object containing the asset number, contractor, and type of operation.
     * @return A `WorkshopWOList` object containing the updated workshop work order information.
     * @throws GenericException If equipment, MBM record, or work orders are not found, or if required data is missing.
     */
    public WorkshopWOList confirmWorkshopWorkOrder(CollectReturnRequest collectReturnRequest) throws GenericException {
        WorkshopWOList workshopWOList = new WorkshopWOList();
        String name = ((Map<String, String>) ThreadLocalUtil.get()).get("displayName");

        // Step 1: Retrieve MemmsEquipment by assetNumber
        MemmsEquipment memmsEquipment = memmsEquipmentRepository.findByAssetNumber(collectReturnRequest.getAssetNumber());
        memmsEquipment.setEquipmentCollectedBy(collectReturnRequest.getContractor());
        memmsEquipmentRepository.save(memmsEquipment);
        if (memmsEquipment == null) {
            throw new GenericException("Equipment not found for asset number: " + collectReturnRequest.getAssetNumber());
        }

        //TODO
        // More efficient batch processing
        List<MemmsWorkOrder> otherWorkOrders = memmsWorkOrderRepository.findByAssetNumberAndMaintenanceBodyNot(
                memmsEquipment.getAssetNumber(), collectReturnRequest.getContractor());

        List<ServiceEvent> eventsToDelete = new ArrayList<>();
        List<MemmsWorkOrder> workOrdersToUpdate = new ArrayList<>();

        for (MemmsWorkOrder workOrder : otherWorkOrders) {
            List<ServiceEvent> events = serviceEventRepository.findWorkshopServiceEventsByWorkOrderNumberAndSeStatus(
                    workOrder.getWorkOrderNumber(), Await_Collect.getDisplayValue()
            );
            for (ServiceEvent event : events) {
                eventsToDelete.add(event);
                workOrder.setWorkOrderStatus(event.getWoOldSubStatus());
            }
            if (!events.isEmpty()) {
                workOrdersToUpdate.add(workOrder);
            }
        }

        // Batch delete ServiceEvents
        if (!eventsToDelete.isEmpty()) {
            serviceEventRepository.deleteAll(eventsToDelete);
        }

        // Batch update MemmsWorkOrders
        if (!workOrdersToUpdate.isEmpty()) {
            memmsWorkOrderRepository.saveAll(workOrdersToUpdate);
        }

        // Step 2: Populate AssetDetails
        WorkshopWOList.AssetDetails assetDetails = new WorkshopWOList.AssetDetails();
        assetDetails.setEquipmentStatus(EquipmentStatus.getPositionByName(memmsEquipment.getEquipmentStatus()));
        assetDetails.setSerialNo(memmsEquipment.getSerialNumber());
        assetDetails.setHospital(memmsEquipment.getHospitalCode());
        assetDetails.setLocation(memmsEquipment.getLocationCode());
        assetDetails.setManufacturer(memmsEquipment.getManufacturer());
        assetDetails.setAssetNumber(memmsEquipment.getAssetNumber());
        assetDetails.setAssetDescription(memmsEquipment.getAssetDescription());
        assetDetails.setAssetOwner(memmsEquipment.getAssetOwner());
        assetDetails.setAssetDepartment(memmsEquipment.getAssetOwner());
        assetDetails.setAssetContractor(memmsEquipment.getMaintBody());
        assetDetails.setModel(memmsEquipment.getModel());
        assetDetails.setBrand(memmsEquipment.getBrand());
        assetDetails.setClusterCode(memmsEquipment.getClusterCode());
        assetDetails.setMaintContractNumber(memmsEquipment.getMaintContractNumber());
        assetDetails.setMaintBody(memmsEquipment.getMaintBody());
        assetDetails.setMaintJointDate(memmsEquipment.getMaintJointDate());
        assetDetails.setMaintExpiryDate(memmsEquipment.getMaintExpiryDate());
        assetDetails.setResponseTime(memmsEquipment.getResponseTime());
        assetDetails.setMaxRepairTime(memmsEquipment.getMaxRepairTime());
        assetDetails.setLastPmDate(memmsEquipment.getLastPmDate());
        assetDetails.setMaintContractPerson(memmsEquipment.getMaintContractPerson());
        assetDetails.setMaintContractEmail(memmsEquipment.getMaintContractEmail());
        assetDetails.setMaintContractPhone(memmsEquipment.getMaintContractPhone());
        assetDetails.setDob(memmsEquipment.getDOB());
        workshopWOList.setAssetDetails(assetDetails);

        // Step 3: Find MBM record using item_code, manufacturer, brand, and model
        MBM mbmInfo = mbmRepository.findFirstByItemCodeAndManufacturerAndBrandAndModelAndActiveEquipmentGreaterThan(
                memmsEquipment.getItemCode(),
                memmsEquipment.getManufacturer(),
                memmsEquipment.getBrand(),
                memmsEquipment.getModel(),
                0 // Check if active_equipment is 1
        );
        if (mbmInfo == null) {
            throw new GenericException("MBM record not found for the given equipment details.");
        }
        workshopWOList.setMbmId(mbmInfo.getId());

        // Step 4: Count documents in the document database related to the MBM ID
        int documentCount = documentRepository.countByMbmId(mbmInfo.getId());
        workshopWOList.setManualLibraryRecords(documentCount);

        //------------------------------------------------------------------------------------------------------------

        // Step 5: Retrieve work orders by asset number and contractor
        List<MemmsWorkOrder> workOrders = memmsWorkOrderRepository.findByAssetNumberAndMaintenanceBody(
                collectReturnRequest.getAssetNumber(), collectReturnRequest.getContractor());
        if (workOrders.isEmpty()) {
            throw new GenericException("No work orders found for asset number: " + collectReturnRequest.getAssetNumber() +
                    " and contractor: " + collectReturnRequest.getContractor());
        }

        // Step 6: Filter service events based on type and group by maintenanceBody
        Map<String, WorkshopWOList.Maintenance> maintenanceMap = new HashMap<>();
        String seStatus = "Collect".equalsIgnoreCase(collectReturnRequest.getType()) ? Await_Collect.getDisplayValue() : In_Progress.getDisplayValue();

// Step 6.1: Fetch all relevant service events in a single query
        List<Integer> workOrderNumbers = workOrders.stream()
                .map(MemmsWorkOrder::getWorkOrderNumber)
                .collect(Collectors.toList());

        List<ServiceEvent> serviceEvents = serviceEventRepository.findByWorkOrderNumbersAndSeStatusesAndSeType(
                workOrderNumbers, Collections.singletonList(seStatus), "Workshop");

        // Step 6.2: Update seStatus of the retrieved service events and also the Work Order Status of the relative Work Order
        List<ServiceEvent> updatedServiceEvents = new ArrayList<>();
        List<MemmsWorkOrder> updatedWorkOrders = new ArrayList<>();

        for (ServiceEvent serviceEvent : serviceEvents) {
            serviceEvent.setSeStatus(Collected.getDisplayValue());
            serviceEvent.setCollectionTime(new Date());
            serviceEvent.setCollectionConfirmed(name);
            serviceEvent.setModifiedBy(name);
            serviceEvent.setModifiedDtm(new Date());
            updatedServiceEvents.add(serviceEvent);

            MemmsWorkOrder workOrder = memmsWorkOrderRepository.findByWorkOrderNumber(serviceEvent.getWorkOrderNumber());
            if (workOrder != null) {
                workOrder.setWorkOrderStatus(Attended.getDisplayValue());
                workOrder.setLastUpdateDateTime(new Date());
                workOrder.setLastUpdatedBy(name);
                updatedWorkOrders.add(workOrder);
            }
        }

        // Batch save
        serviceEventRepository.saveAll(updatedServiceEvents);
        memmsWorkOrderRepository.saveAll(updatedWorkOrders);

        // Step 6.3: Process service events
        for (ServiceEvent serviceEvent : serviceEvents) {
            MemmsWorkOrder workOrder = workOrders.stream()
                    .filter(wo -> Objects.equals(wo.getWorkOrderNumber(), serviceEvent.getWorkOrderNumber()))
                    .findFirst()
                    .orElse(null);

            if (workOrder != null) {
                maintenanceMap.computeIfAbsent(workOrder.getMaintenanceBody(), key -> new WorkshopWOList.Maintenance(key, new ArrayList<>()))
                        .getWorkOrderInfoList()
                        .add(new WorkshopWOList.WorkOrderInfo(
                                workOrder.getWorkOrderNumber(),
                                serviceEvent.getSeNum(),
                                workOrder.getWorkOrderType(),
                                WorkOrderStatus.getPositionByName(workOrder.getWorkOrderStatus()),
                                workOrder.getWorkOrderDescription(),
                                workOrder.getMaintenanceBody(),
                                serviceEvent.getScheduledCollectedDate(),
                                convertToRecord(serviceEvent)
                        ));
            }
        }

        // Step 7: Set the grouped maintenance list and type
        workshopWOList.setType("Collect".equalsIgnoreCase(collectReturnRequest.getType()) ? "Confirm Collect" : "Confirm Return");
        workshopWOList.setMaintenanceList(new ArrayList<>(maintenanceMap.values()));

        return workshopWOList;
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
        record.setMaintStaffName(serviceEvent.getMaintStaffName());
        record.setEngineerName(maintStaffRepository.findByStaffId(serviceEvent.getMaintStaffId()).getFirstName() +
                " " + maintStaffRepository.findByStaffId(serviceEvent.getMaintStaffId()).getLastName());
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

    public String get2Dbarcode(String barcode1D) throws GenericException {
        String barcode1DEncoded = barcode1D.replace("C-", "").toLowerCase();
        Barcode1d barcode2d = barcode1dRepository.findByHashCode(barcode1DEncoded);
        if (barcode2d == null) {
            throw new GenericException("Hashcode not found in the database.");
        }
        return barcode2d.getCheckoutInfo();
    }
}

