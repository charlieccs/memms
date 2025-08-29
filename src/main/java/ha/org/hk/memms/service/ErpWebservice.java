package ha.org.hk.memms.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ha.org.hk.memms.component.SmbServer;
import ha.org.hk.memms.enumdata.EamWorkOrderStatus;
import ha.org.hk.memms.enumdata.WorkOrderStatus;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.*;
import ha.org.hk.memms.pojo.vo.request.EamWorkOrderFileUpload;
import ha.org.hk.memms.pojo.vo.request.ErpEamWorkOrderGet;
import ha.org.hk.memms.pojo.vo.request.ErpMemmsWoItem;
import ha.org.hk.memms.pojo.vo.response.ErpWorkOrder;
import ha.org.hk.memms.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;
import springfox.documentation.spring.web.json.Json;

import javax.activation.MimetypesFileTypeMap;
import javax.transaction.Transactional;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static ha.org.hk.memms.enumdata.EamWorkOrderStatus.*;
import static ha.org.hk.memms.enumdata.EamWorkOrderStatus.Closed;
import static ha.org.hk.memms.enumdata.EquipmentStatus.Out_Of_Service;
import static ha.org.hk.memms.enumdata.WorkOrderStatus.*;

@Service
@Slf4j
public class ErpWebservice {
    @Autowired
    private WorkOrderFileRepository workOrderFileRepository;
    @Autowired
    QuartzControlRepository quartzControlRepository;
    @Autowired
    private EamWorkOrderRepository eamWorkOrderRepository;
    @Autowired
    private MemmsEquipmentRepository equipmentRepository;
    @Autowired
    private MemmsWorkOrderRepository memmsWorkOrderRepository;
    @Autowired
    private EquipmentStatusLogRepository equipmentStatusLogRepository;
    @Value("${spring.quartz.dummyData}")
    private Boolean isDummyData;
    @Value("${memms.svc.erp.workOrder.pushData.url}")
    private String pushErpUrl;
    @Value("${memms.svc.erp.workOrder.getData.url}")
    private String getErpUrl;
    @Value("${memms.svc.erp.workOrder.uploadFile.url}")
    private String uploadErpFileUrl;

    @Value("${memms.svc.erp.workOrder.username}")
    private String userName;
    @Value("${memms.svc.erp.workOrder.password}")
    private String password;
    @Autowired
    private SmbServer smbServer;
    @Value("${memms.svc.erp.workOrder.uploadFile.apiGatewayKey}")
    private String eRPAPIGatewayKey;
    @Value("${memms.svc.erp.apiGatewayKey}")
    private String erpWOItemGatewayKey;
    @Autowired
    private MemmsEquipmentRepository memmsEquipmentRepository;
    @Autowired
    private MaintVendorRepository maintVendorRepository;

    public void updateEamWorkOrder(ErpEamWorkOrderGet inputParam) throws GenericException {
        JSONObject responseFromErp = erpEamWorkOrderGet(inputParam);
        JSONArray erpWorkOrders = obtainTargetDataSet("XXEAM_MEMMS_WO_INFO_ITEM",responseFromErp);
        refreshEamWorkOrder(verifyErpEamWorkOrder(convertToEamWorkOrder(erpWorkOrders)));
    }

    public List<ErpWorkOrder> verifyErpEamWorkOrder(List<ErpWorkOrder> webserviceRecords){
        Map<Integer, Boolean> assetNumbers = equipmentRepository.getAllAssetNumber().stream().collect(Collectors.toMap(Function.identity(), e-> true));
        webserviceRecords.removeIf(webserviceRecord -> !assetNumbers.containsKey(webserviceRecord.getASSET_NUMBER()));
        return webserviceRecords;
    }

    @Transactional(rollbackOn = Exception.class)
    public void uploadErpWorkOrder () throws GenericException {
        List<String> statusToUpload = Arrays.asList(
                new String[]{
                    Pending_Review.getDisplayValue(),
                    Reviewed.getDisplayValue()
                });

        List<MemmsWorkOrder> uploadWorkorderList = memmsWorkOrderRepository.findAllWorkOrderToBeUploadToErp(statusToUpload);
        if(CollectionUtils.isEmpty(uploadWorkorderList)){
            log.info("uploadErpWorkOrder no record need update! ");
            return;
        }
        List<ErpMemmsWoItem> webserviceRecords = memmsWorkOrderRepository.findAllErpPushItemsByWorkOrderNummberIn(uploadWorkorderList.stream().map(MemmsWorkOrder::getWorkOrderNumber).collect(Collectors.toList()));
        JSONObject result = modifyErpEamWorkOrder(webserviceRecords);



        uploadWorkorderList.stream().forEach(
                dbRecord -> {
                    dbRecord.setSyncedEAM("Y");
                    dbRecord.versionIncrement();
                }
        );
        memmsWorkOrderRepository.saveAll(uploadWorkorderList);

    }

    public void uploadErpWorkOrderFile(){
        log.info("Starting uploadErpWorkOrderFile method");
        List<MemmsWorkOrder> uploadWorkorderList = memmsWorkOrderRepository.findAllWorkOrderFileToBeUploadToErp(Reviewed.getDisplayValue());
        List<MemmsWorkOrder> successUploadList = new ArrayList<>();
        log.info("Found {} work orders to be uploaded", uploadWorkorderList.size());
        log.info("uploadWorkorderList: "+uploadWorkorderList);
        List<Integer> workOrderList = uploadWorkorderList.stream().map(e -> e.getWorkOrderNumber()).collect(Collectors.toList());
        log.info("Work order to be uploaded: {}", workOrderList);
        List<MemmsWorkOrderFile> workOrderFiles = workOrderFileRepository.findMemmsWorkOrderFilesByWorkOrderNumberIn(workOrderList);
        Map<Integer, List<MemmsWorkOrderFile>> workOrderFilesMap = workOrderFiles.stream().collect(Collectors.groupingBy(MemmsWorkOrderFile::getWorkOrderNumber));
        log.info("Found {} work order files to be uploaded", workOrderFiles.size());
        uploadWorkorderList.stream().forEach(
                uploadWorkorder -> {
                    try{
                        uploadWOFile(workOrderFilesMap.get(uploadWorkorder.getWorkOrderNumber()));
                        successUploadList.add(uploadWorkorder);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
        );
        successUploadList.stream().forEach(
                dbRecord -> {
                    dbRecord.setSyncedEAMFile("Y");
                }
        );
        log.info("Work order upload success: {}", successUploadList);
        memmsWorkOrderRepository.saveAll(successUploadList);
        log.info("Completed uploadErpWorkOrderFile method");
    }

    private void uploadWOFile(List<MemmsWorkOrderFile> workOrderFiles) {
        if(CollectionUtils.isEmpty(workOrderFiles)){
            return;
        }
        workOrderFiles.stream().forEach( workOrderFile -> {
            try {
                eamWorkOrderFileUpload(prepareEamWorkOrderFileUploadRequest(workOrderFile));
            } catch (GenericException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private EamWorkOrderFileUpload prepareEamWorkOrderFileUploadRequest(MemmsWorkOrderFile workOrderFile) {
        log.info("Preparing EamWorkOrderFileUpload request for work order file: {}", workOrderFile.getFileName());
        EamWorkOrderFileUpload input = new EamWorkOrderFileUpload();
        try {
            byte[] fileByte = smbServer.downloadFile(workOrderFile.getFilePath());
            input.setP_FILE_NAME(workOrderFile.getFileName());
            input.setP_FILE_DESC("File uploaded by MEMMS");
            input.setP_FILE_TITLE(workOrderFile.getFileName());
            input.setP_FILE_CONTENT( Base64.getEncoder().encodeToString(fileByte));
            input.setP_WO_NUMBER(workOrderFile.getWorkOrderNumber().toString());
            input.setP_FILE_TYPE(new MimetypesFileTypeMap().getContentType(workOrderFile.getFileName()));

            log.info("input: "+ input);

        } catch (GenericException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return input;
    }


    public JSONObject batchUpdateErpEamWorkOrder(List<Integer> erpWorkOrderIds ) throws GenericException {
        List<ErpMemmsWoItem> erpMemmsWoItems = memmsWorkOrderRepository.findAllErpPushItemsByWorkOrderNummberIn(erpWorkOrderIds);
        return modifyErpEamWorkOrder(erpMemmsWoItems);
    }

    public JSONObject modifyErpEamWorkOrder(List<ErpMemmsWoItem> webserviceRecords) throws GenericException {

        LinkedHashMap<String, Object> payload= new LinkedHashMap<String, Object>();
        LinkedHashMap<String, Object> xxeamItemMbmInfoInput = new LinkedHashMap<String, Object>();
        LinkedHashMap<String, String> restHeader= new LinkedHashMap<String, String>();
        LinkedHashMap<String, List<Map<String, Object>>> memmsWO = new LinkedHashMap<String, List<Map<String, Object>>>();
        LinkedHashMap<String, Object> memmsWOItem = new LinkedHashMap();

        memmsWOItem.put( "MEMMS_WO_ITEM", listToMap(webserviceRecords));
        memmsWO.put("MEMMS_WO", Arrays.asList(new Map[]{memmsWOItem}));
        restHeader.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/XXEAMmemmswo/header");
        restHeader.put("Responsibility", "PREFERENCES");
        restHeader.put("RespApplication", "ICX");
        restHeader.put("SecurityGroup", "STANDARD");
        restHeader.put("NLSLanguage", "AMERICAN");
        xxeamItemMbmInfoInput.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/XXEAMmemmswo/xxeam_memms_wo_creation/");
        xxeamItemMbmInfoInput.put("RESTHeader",restHeader);
        xxeamItemMbmInfoInput.put("InputParameters", memmsWO);

        payload.put("XXEAM_MEMMS_WO_CREATION_Input",xxeamItemMbmInfoInput);
        log.info("Push to ERP Payload Json: "+ payload);
        if (isDummyData) {
            return (JSONObject) JSON.toJSON(payload);
        }

        try{
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(userName, password);
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-gateway-apikey",erpWOItemGatewayKey );            // Set Content Type to multipart/form-data
            RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());

            log.info("Push to ERP Header: "+ headers.toString());
            // POST form data
            HttpEntity requestEntity = new HttpEntity<>(payload, headers);
//            "https://erpeapidv.home.corp.ha.org.hk:13115/webservices/rest/XXEAMmemmswo/xxeam_memms_wo_creation/"
            ResponseEntity<JSONObject> response = restTemplate.exchange(pushErpUrl, HttpMethod.POST, requestEntity, JSONObject.class);

            return response.getBody();
        }catch(Exception e){
            e.printStackTrace();
            throw new GenericException("Push to ERP API Fail");
        }
    }

    public static List<LinkedHashMap<String,String>> listToMap(List<ErpMemmsWoItem> webserviceRecords) {
        List<LinkedHashMap<String, String>> mapList = new ArrayList<>();

        for (ErpMemmsWoItem wo : webserviceRecords) {
            LinkedHashMap<String, String> map = new LinkedHashMap<>();
            Field[] fields = wo.getClass().getDeclaredFields(); // 獲取所有屬性
            for (Field field : fields) {
                field.setAccessible(true); // 設置可訪問性
                Object value = null; // 獲取屬性值
                try {
                    value = field.get(wo);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
                map.put(field.getName(), value != null ? value.toString() : null); // 將屬性名稱和值放入 Map
            }
            mapList.add(map);
        }
        return mapList;
    }

    public JSONObject eamWorkOrderFileUpload(EamWorkOrderFileUpload inputParam) throws GenericException {
        Map<String, Object> payload= new HashMap<String, Object>();
        Map<String, Object> input = new HashMap<>();
        Map<String, String> restHeader= new HashMap<String, String>();
        restHeader.put("Responsibility", "PREFERENCES");
        restHeader.put("RespApplication", "ICX");
        restHeader.put("SecurityGroup", "STANDARD");
        restHeader.put("NLSLanguage", "AMERICAN");
        input.put("RESTHeader",restHeader);
        input.put("InputParameters", inputParam);
        payload.put("Input", input);

        log.info("payload: "+payload);

        try{
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(userName, password);
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-gateway-apikey", eRPAPIGatewayKey);

            // Set Content Type to multipart/form-data
            RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
            log.info("Upload EamWOFile Header: "+ headers.toString());
            // POST form data
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
            if (isDummyData){
                return (JSONObject) JSON.toJSON(payload);
            }

            ResponseEntity<JSONObject> response = restTemplate.exchange( uploadErpFileUrl, HttpMethod.POST, requestEntity, JSONObject.class);
            log.info("Upload EamWOFile response: "+ response.getBody());
            return response.getBody();

        }catch (Exception e){
            e.printStackTrace();
            throw new GenericException("WO File upload Failed");
        }
    }

    public JSONObject erpEamWorkOrderGet(ErpEamWorkOrderGet inputParam) throws GenericException {
        if(isDummyData){
            String result = "{\n  \"OutputParameters\" : {\n    \"@xmlns\" : \"http://xmlns.oracle.com/apps/eam/rest/XXEAMmemmswo/xxeam_memms_wo_info/\",\n    \"@xmlns:xsi\" : \"http://www.w3.org/2001/XMLSchema-instance\",\n    \"XXEAM_MEMMS_WO_INFO\" : {\n      \"XXEAM_MEMMS_WO_INFO_ITEM\" : [ {\n        \"WORK_ORDER_NUMBER\" : \"14473343\",\n        \"HOSPITAL_CODE\" : \"PYN\",\n        \"WORK_ORDER_TYPE\" : \"Corrective\",\n        \"WORK_ORDER_STATUS\" : \"Released\",\n        \"ASSET_NUMBER\" : \"1400132\",\n        \"SERIAL_NUMBER\" : \"JHMRP1850LC200130 (WX9919)\",\n        \"ITEM_CODE\" : \"1253275\",\n        \"ITEM_MANUFACTURER\" : \"HONDA MOTOR CO. LTD\",\n        \"ITEM_BRAND\" : \"HONDA\",\n        \"ITEM_MODEL\" : \"STEPWGN RP185LL KU\",\n        \"WORK_REQUEST_NUM\" : \"3734861\",\n        \"DISINFECTION_STATUS\" : \"NOT NECESSARY\",\n        \"CM_BREAKDOWN_DATE_TIME\" : \"2023-03-15T10:44:00.000+08:00\",\n        \"MAINTENANCE_BODY\" : \"CROWN MOTORS LTD.\",\n        \"CALL_RECEIVED_DATE_TIME\" : null,\n        \"EQUIP_RECEIVED_DATE_TIME\" : null,\n        \"ATTENDANCE_DATE_TIME\" : null,\n        \"CM_REINSTATEMENT_DATE_TIME\" : null,\n        \"TECHNICIAN_NAME\" : null,\n        \"RESPONSE_DATE_TIME\" : null,\n        \"FAILURE_CAUSE_CODE\" : null,\n        \"FAILURE_SYMPTOM_CODE\" : null,\n        \"REPAIR_RESOLUTION_CODE\" : null,\n        \"LABOUR_COST\" : null,\n        \"SPARE_PART_COST\" : null,\n        \"SPARE_PART_DESCRIPTION\" : null,\n        \"WORK_ORDER_DESCRIPTION\" : \"WX9919 CROWN MOTORS LTD\\nParts Replacement, replace engine oil filtr, air filter and standard maintenance\",\n        \"PM_SCHEDULED_DATE_TIME\" : \"2023-03-15T10:44:00.000+08:00\",\n        \"EQUIPMENT_SENT_TO_WORKSHOP\" : \"YES\",\n        \"HA_CONTACT_PERSON_AND_PHONE\" : \"KWOK, Sai On (2595 6073) \",\n        \"HA_CONTACT_EMAIL\" : \"KSO306@HA.ORG.HK\",\n        \"MAINTENANCE_CONTRACT_NUMBER\" : null,\n        \"SUPPLIER_AGREEMENT_NUMBER\" : null,\n        \"EQUIPMENT_CONDITION\" : null,\n        \"RESULT_AND_ACTION_TAKEN\" : null,\n        \"SERVICE_REPORT_REFERENCE\" : null,\n        \"ADDITIONAL_LABOUR_COST\" : null,\n        \"ADDITIONAL_MATERIAL_COST\" : null,\n        \"ADDITIONAL_MATERIAL_DESCRIPTION\" : null,\n        \"PM_COMPLETION_DATE_TIME\" : \"2023-03-15T10:44:00.000+08:00\",\n        \"PM_NON_COMPLIANCE_REASON\" : null,\n        \"WORK_ORDER_COMPLETED_BY\" : null,\n        \"VENDOR_REFERENCE_NUMBER\" : null,\n        \"REMARK_FOR_VENDOR\" : \"Handled by P&MM (Ext: 5591/6030)\",\n        \"REMARK_FOR_USER\" : null,\n        \"WORK_ORDER_CREATION_DATE_TIME\" : \"2023-03-15T10:52:27.000+08:00\",\n        \"WORK_ORDER_CREATION_BY\" : \"KSO306\",\n        \"LAST_UPDATE_DATE_TIME\" : \"2023-04-13T14:12:57.000+08:00\",\n        \"LAST_UPDATED_BY\" : \"CCS251\"\n      }, {\n        \"WORK_ORDER_NUMBER\" : \"14473340\",\n        \"HOSPITAL_CODE\" : \"PYN\",\n        \"WORK_ORDER_TYPE\" : \"Corrective\",\n        \"WORK_ORDER_STATUS\" : \"Released\",\n        \"ASSET_NUMBER\" : \"1729452\",\n        \"SERIAL_NUMBER\" : \"JHMRP1850LC200130 (WX9919)\",\n        \"ITEM_CODE\" : \"1253275\",\n        \"ITEM_MANUFACTURER\" : \"HONDA MOTOR CO. LTD\",\n        \"ITEM_BRAND\" : \"HONDA\",\n        \"ITEM_MODEL\" : \"STEPWGN RP185LL KU\",\n        \"WORK_REQUEST_NUM\" : \"3734861\",\n        \"DISINFECTION_STATUS\" : \"NOT NECESSARY\",\n        \"CM_BREAKDOWN_DATE_TIME\" : \"2023-03-15T10:44:00.000+08:00\",\n        \"MAINTENANCE_BODY\" : \"CROWN MOTORS LTD.\",\n        \"CALL_RECEIVED_DATE_TIME\" : null,\n        \"EQUIP_RECEIVED_DATE_TIME\" : null,\n        \"ATTENDANCE_DATE_TIME\" : null,\n        \"CM_REINSTATEMENT_DATE_TIME\" : null,\n        \"TECHNICIAN_NAME\" : null,\n        \"RESPONSE_DATE_TIME\" : null,\n        \"FAILURE_CAUSE_CODE\" : null,\n        \"FAILURE_SYMPTOM_CODE\" : null,\n        \"REPAIR_RESOLUTION_CODE\" : null,\n        \"LABOUR_COST\" : null,\n        \"SPARE_PART_COST\" : null,\n        \"SPARE_PART_DESCRIPTION\" : null,\n        \"WORK_ORDER_DESCRIPTION\" : \"WX9919 CROWN MOTORS LTD\\nParts Replacement, replace engine oil filtr, air filter and standard maintenance\",\n        \"PM_SCHEDULED_DATE_TIME\" : \"2023-03-15T10:44:00.000+08:00\",\n        \"EQUIPMENT_SENT_TO_WORKSHOP\" : \"YES\",\n        \"HA_CONTACT_PERSON_AND_PHONE\" : \"KWOK, Sai On (2595 6073) \",\n        \"HA_CONTACT_EMAIL\" : \"KSO306@HA.ORG.HK\",\n        \"MAINTENANCE_CONTRACT_NUMBER\" : null,\n        \"SUPPLIER_AGREEMENT_NUMBER\" : null,\n        \"EQUIPMENT_CONDITION\" : null,\n        \"RESULT_AND_ACTION_TAKEN\" : null,\n        \"SERVICE_REPORT_REFERENCE\" : null,\n        \"ADDITIONAL_LABOUR_COST\" : null,\n        \"ADDITIONAL_MATERIAL_COST\" : null,\n        \"ADDITIONAL_MATERIAL_DESCRIPTION\" : null,\n        \"PM_COMPLETION_DATE_TIME\" : \"2023-03-15T10:44:00.000+08:00\",\n        \"PM_NON_COMPLIANCE_REASON\" : null,\n        \"WORK_ORDER_COMPLETED_BY\" : null,\n        \"VENDOR_REFERENCE_NUMBER\" : null,\n        \"REMARK_FOR_VENDOR\" : \"Handled by P&MM (Ext: 5591/6030)\",\n        \"REMARK_FOR_USER\" : null,\n        \"WORK_ORDER_CREATION_DATE_TIME\" : \"2023-03-15T10:52:27.000+08:00\",\n        \"WORK_ORDER_CREATION_BY\" : \"KSO306\",\n        \"LAST_UPDATE_DATE_TIME\" : \"2023-04-13T14:12:57.000+08:00\",\n        \"LAST_UPDATED_BY\" : \"CCS251\"\n      },{\n        \"WORK_ORDER_NUMBER\" : \"14659772\",\n        \"HOSPITAL_CODE\" : \"PYN\",\n        \"WORK_ORDER_TYPE\" : \"Corrective\",\n        \"WORK_ORDER_STATUS\" : \"Released\",\n        \"ASSET_NUMBER\" : \"1244870\",\n        \"SERIAL_NUMBER\" : \"JN1MC2E26Z0006946 (UH3601)\",\n        \"ITEM_CODE\" : \"1009946\",\n        \"ITEM_MANUFACTURER\" : \"NISSAN MOTOR CO LTD\",\n        \"ITEM_BRAND\" : \"NISSAN\",\n        \"ITEM_MODEL\" : \"NV350 URVAN AT LUX\",\n        \"WORK_REQUEST_NUM\" : \"3779735\",\n        \"DISINFECTION_STATUS\" : \"NOT NECESSARY\",\n        \"CM_BREAKDOWN_DATE_TIME\" : \"2023-04-04T14:18:00.000+08:00\",\n        \"MAINTENANCE_BODY\" : \"CROWN MOTORS LTD.\",\n        \"CALL_RECEIVED_DATE_TIME\" : null,\n        \"EQUIP_RECEIVED_DATE_TIME\" : null,\n        \"ATTENDANCE_DATE_TIME\" : null,\n        \"CM_REINSTATEMENT_DATE_TIME\" : null,\n        \"TECHNICIAN_NAME\" : null,\n        \"RESPONSE_DATE_TIME\" : null,\n        \"FAILURE_CAUSE_CODE\" : null,\n        \"FAILURE_SYMPTOM_CODE\" : null,\n        \"REPAIR_RESOLUTION_CODE\" : null,\n        \"LABOUR_COST\" : null,\n        \"SPARE_PART_COST\" : null,\n        \"SPARE_PART_DESCRIPTION\" : null,\n        \"WORK_ORDER_DESCRIPTION\" : \"UH3601 CROWN MOTORS LTD\\nParts Replacement, replace Electric wire connector and Check Rear Cam\",\n        \"PM_SCHEDULED_DATE_TIME\" : \"2023-04-04T14:18:00.000+08:00\",\n        \"EQUIPMENT_SENT_TO_WORKSHOP\" : \"YES\",\n        \"HA_CONTACT_PERSON_AND_PHONE\" : \"KWOK, Sai On (2595 6073) \",\n        \"HA_CONTACT_EMAIL\" : \"KSO306@HA.ORG.HK\",\n        \"MAINTENANCE_CONTRACT_NUMBER\" : null,\n        \"SUPPLIER_AGREEMENT_NUMBER\" : null,\n        \"EQUIPMENT_CONDITION\" : null,\n        \"RESULT_AND_ACTION_TAKEN\" : null,\n        \"SERVICE_REPORT_REFERENCE\" : null,\n        \"ADDITIONAL_LABOUR_COST\" : null,\n        \"ADDITIONAL_MATERIAL_COST\" : null,\n        \"ADDITIONAL_MATERIAL_DESCRIPTION\" : null,\n        \"PM_COMPLETION_DATE_TIME\" : \"2023-04-04T14:18:00.000+08:00\",\n        \"PM_NON_COMPLIANCE_REASON\" : null,\n        \"WORK_ORDER_COMPLETED_BY\" : null,\n        \"VENDOR_REFERENCE_NUMBER\" : null,\n        \"REMARK_FOR_VENDOR\" : \"Handled by P&MM (Ext: 6030/5571)\",\n        \"REMARK_FOR_USER\" : null,\n        \"WORK_ORDER_CREATION_DATE_TIME\" : \"2023-04-12T15:59:28.000+08:00\",\n        \"WORK_ORDER_CREATION_BY\" : \"SCY189\",\n        \"LAST_UPDATE_DATE_TIME\" : \"2023-04-12T15:59:28.000+08:00\",\n        \"LAST_UPDATED_BY\" : \"NFH930\"\n      } ]\n    }\n  }\n}";
            JSONObject jo = (JSONObject) JSONObject.parse(result);
            return jo;
        }
        Map<String, Object> payload= new HashMap<String, Object>();
        Map<String, Object> xxeamItemMbmInfoInput = new HashMap<String, Object>();
        Map<String, String> restHeader= new HashMap<String, String>();
        restHeader.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/XXEAMmemmswo/header");
        restHeader.put("NLSLanguage", "AMERICAN");
        restHeader.put("RespApplication", "ICX");
        restHeader.put("Responsibility", "PREFERENCES");
        restHeader.put("SecurityGroup", "STANDARD");
        xxeamItemMbmInfoInput.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/xxeammemmswo/xxeam_memms_wo_info");
        xxeamItemMbmInfoInput.put("RESTHeader",restHeader);
        xxeamItemMbmInfoInput.put("InputParameters", inputParam);

        payload.put("XXEAM_MEMMS_WO_INFO_Input",xxeamItemMbmInfoInput);

        try{
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(userName, password);
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-gateway-apikey",erpWOItemGatewayKey);
            // Set Content Type to multipart/form-data
            RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());


            //            BeanUtils.copyProperties(jo.getJSONObject("OutputParameters").getJSONObject("XXEAM_MEMMS_WO_INFO").getJSONArray("XXEAM_MEMMS_WO_INFO_ITEM").get(0), eWo);
            // POST form data
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
            //"https://erpeapidv.home.corp.ha.org.hk:13115/webservices/rest/XXEAMmemmswo/xxeam_memms_wo_info/"
            ResponseEntity<JSONObject> response = restTemplate.exchange( getErpUrl, HttpMethod.POST, requestEntity, JSONObject.class);
            log.info("RefreshEAMWorkOrder --- Get Erp work order Success");
            return response.getBody();
        }catch(Exception e){
            e.printStackTrace();
            log.info("RefreshEAMWorkOrder --- Get Erp work order Failed");
            throw new GenericException("Get Erp work order Failed");
        }
    }

    public JSONArray obtainTargetDataSet (String targetName, JSONObject source){
        for(String fieldName: source.keySet()){
            if(targetName.equals(fieldName)){
                try{
                    return source.getJSONArray(fieldName);
                }catch(Exception e){
                    JSONArray result = new JSONArray();
                    result.add(source.getJSONObject(fieldName));
                    return result;
                }
            }else{
                if(source.get(fieldName) instanceof JSONObject){
                    return obtainTargetDataSet(targetName, (JSONObject) source.get(fieldName));
                }
                if(source.get(fieldName) instanceof LinkedHashMap){
                    return obtainTargetDataSet(targetName, new ObjectMapper().convertValue(source.get(fieldName), JSONObject.class));
                }

            }
        }
        return null;
    }

    public List<ErpWorkOrder> convertToEamWorkOrder(JSONArray webServiceResponse){
        List<ErpWorkOrder> result = new ArrayList<>();
        if(!ObjectUtils.isEmpty(webServiceResponse))
            for(Object singleData: webServiceResponse){
                result.add(new ObjectMapper().convertValue(singleData, ErpWorkOrder.class));
            }
        return result;
    }

    public void refreshEamWorkOrder(List<ErpWorkOrder> webServiceRecord) {
        List<Integer> workOrderNumber = webServiceRecord.stream()
                .map(ErpWorkOrder::getWORK_ORDER_NUMBER)
                .collect(Collectors.toList());

        Map<Integer, ErpWorkOrder> webserviceRecordMap = webServiceRecord.stream().collect(Collectors.toMap(ErpWorkOrder::getWORK_ORDER_NUMBER, Function.identity()));

        List<EamWorkOrder> dbRecords = eamWorkOrderRepository.findEamWorkOrdersByWorkOrderNumberIn(workOrderNumber);
        List<EquipmentStatusLog> toBeSavedEquipmentStatusLog = new ArrayList<>();
        List<MemmsEquipment> memmsEquipmentList = equipmentRepository.findAll();
        Map<String, MaintVendor> maintVendorMap = maintVendorRepository.findAll().stream().
                collect(Collectors.toMap(MaintVendor::getVendorName, Function.identity()));
        List<MemmsEquipment> toBeSavedEquipment = new ArrayList<>();
        Map<Integer, MemmsEquipment> memmsEquipmentMap = memmsEquipmentList.stream()
                .collect(Collectors.toMap(MemmsEquipment::getAssetNumber, Function.identity()));


        for (EamWorkOrder dbRecord : dbRecords) {
            String originalDbRecordStatus =  dbRecord.getWorkOrderStatus();
            ErpWorkOrder webserviceSingleRecord = webserviceRecordMap.get(dbRecord.getWorkOrderNumber());
            if (webserviceSingleRecord != null) {
//                BeanUtils.copyProperties(webserviceSingleRecord, dbRecord, "id");
                MaintVendor maintVendor = maintVendorMap.get(dbRecord.getMaintenanceBody());
                EamWorkOrder tmpEAMWO = new ObjectMapper().convertValue(webserviceSingleRecord, EamWorkOrder.class);
                MemmsEquipment memmsEquipment = memmsEquipmentMap.get(tmpEAMWO.getAssetNumber());
                BeanUtils.copyProperties(tmpEAMWO, dbRecord, "id", "eAMCompleted", "syncedEAM");
                if (maintVendor != null && "YES".equalsIgnoreCase(maintVendor.getVendorGs1())) {
                    if ("Complete".equalsIgnoreCase(webserviceSingleRecord.getWORK_ORDER_STATUS())){
                        dbRecord.setNeedMemmsComplete("N");
                        dbRecord.setEAMCompleted("Y");
                        if(!dbRecord.getWorkOrderStatus().equalsIgnoreCase(Reviewed.getDisplayValue()))
                            dbRecord.setWorkOrderStatus(Complete.getDisplayValue());
                        else
                            dbRecord.setWorkOrderStatus(Closed.getDisplayValue());
                    }
                }
                if("Corrective".equals(tmpEAMWO.getWorkOrderType())
                        && Unreleased.getDisplayValue().equals(originalDbRecordStatus)
                        && Released.getDisplayValue().equals(tmpEAMWO.getWorkOrderStatus())
                        && !Out_Of_Service.getDisplayValue().equals(memmsEquipment.getEquipmentStatus())){
                    EquipmentStatusLog equipmentStatusLog = new EquipmentStatusLog();
                    equipmentStatusLog.setAssetNumber(tmpEAMWO.getAssetNumber());
                    equipmentStatusLog.setEquipmentStatusOld(memmsEquipment.getEquipmentStatus());
                    memmsEquipment.setEquipmentStatus(Out_Of_Service.getDisplayValue());
                    equipmentStatusLog.setEquipmentStatusNew(Out_Of_Service.getDisplayValue());
                    equipmentStatusLog.setWorkOrderNumber(tmpEAMWO.getWorkOrderNumber());
                    equipmentStatusLog.setCreatedBy("System");
                    equipmentStatusLog.setCreatedDtm(new Date());
                    equipmentStatusLog.setStatusChangeDetails("ERP data load into EAM");
                    toBeSavedEquipmentStatusLog.add(equipmentStatusLog);
                    toBeSavedEquipment.add(memmsEquipment);
                }
                webServiceRecord.remove(webserviceSingleRecord);
            }
        }

        //New record
        for (ErpWorkOrder eWO : webServiceRecord) {
            EamWorkOrder updateToDbRecord = new ObjectMapper().convertValue(eWO, EamWorkOrder.class);
            MemmsEquipment memmsEquipment = memmsEquipmentMap.get(updateToDbRecord.getAssetNumber());
            MaintVendor maintVendor = maintVendorMap.get(updateToDbRecord.getMaintenanceBody());

            if("Corrective".equals(updateToDbRecord.getWorkOrderType())
                    && Released.getDisplayValue().equals(updateToDbRecord.getWorkOrderStatus())
                    && !Out_Of_Service.getDisplayValue().equals(memmsEquipment.getEquipmentStatus())){
                EquipmentStatusLog equipmentStatusLog = new EquipmentStatusLog();
                equipmentStatusLog.setAssetNumber(updateToDbRecord.getAssetNumber());
                equipmentStatusLog.setEquipmentStatusOld(memmsEquipment.getEquipmentStatus());
                memmsEquipment.setEquipmentStatus(Out_Of_Service.getDisplayValue());
                equipmentStatusLog.setEquipmentStatusNew(Out_Of_Service.getDisplayValue());
                equipmentStatusLog.setWorkOrderNumber(updateToDbRecord.getWorkOrderNumber());
                equipmentStatusLog.setCreatedBy("System");
                equipmentStatusLog.setCreatedDtm(new Date());
                equipmentStatusLog.setStatusChangeDetails("ERP data load into EAM");
                toBeSavedEquipmentStatusLog.add(equipmentStatusLog);
                toBeSavedEquipment.add(memmsEquipment);
            }

            if (maintVendor != null && "YES".equalsIgnoreCase(maintVendor.getVendorGs1()))
            {
                updateToDbRecord.setNeedMemmsComplete("N");
                if(!Complete.getDisplayValue().equalsIgnoreCase(eWO.getWORK_ORDER_STATUS())){
                    updateToDbRecord.setEAMCompleted("N");
                }else{
                    updateToDbRecord.setEAMCompleted("Y");
                }
            }
            dbRecords.add(updateToDbRecord);
        }

        if(!toBeSavedEquipment.isEmpty()) {
            log.info("Saving {} new equipment to the database.", toBeSavedEquipment.size());
            memmsEquipmentRepository.saveAll(toBeSavedEquipment);
        }

        if(!toBeSavedEquipmentStatusLog.isEmpty()){
            log.info("Saving {} new equipment status log to the database.", toBeSavedEquipmentStatusLog.size());
            equipmentStatusLogRepository.saveAll(toBeSavedEquipmentStatusLog);
            log.info("New equipment status log saved successfully.");
        } else {
            log.info("No new equipment status log to save.");
        }

        if (dbRecords.size() > 0) {
            eamWorkOrderRepository.saveAll(dbRecords);
        }

        Map<Integer, MemmsWorkOrder> toBeCheckedMemmsworkOrderNumbers = memmsWorkOrderRepository.findWorkOrderNumbersIn(workOrderNumber)
                                                                                                .stream()
                                                                                                .collect(Collectors.toMap(MemmsWorkOrder::getWorkOrderNumber, Function.identity()));
        List<MemmsWorkOrder> toBeSavedMemms = new ArrayList<>();

        for (EamWorkOrder eamWorkOrder : dbRecords) {

            MemmsEquipment memmsEquipment = memmsEquipmentMap.get(eamWorkOrder.getAssetNumber());
            MaintVendor maintVendor = maintVendorMap.get(eamWorkOrder.getMaintenanceBody());
            MemmsWorkOrder memmsWorkOrder = toBeCheckedMemmsworkOrderNumbers.get(eamWorkOrder.getWorkOrderNumber());
            if (ObjectUtils.isEmpty(memmsWorkOrder)){
                if( memmsEquipment != null
                    && "Y".equals(memmsEquipment.getMemmsAsset())
                    && Released.getDisplayValue().equalsIgnoreCase(eamWorkOrder.getWorkOrderStatus())
                ) {

                    log.info("Found equipment with asset number {} and it is a MEMMS asset.", eamWorkOrder.getAssetNumber());
                    MemmsWorkOrder newMemmsWorkOrder = new MemmsWorkOrder();
                    BeanUtils.copyProperties(eamWorkOrder, newMemmsWorkOrder);

                    Date currentDate = new Date();
                    String name = "System";

                    if (maintVendor != null && "YES".equalsIgnoreCase(maintVendor.getVendorGs1()))
                    {

                        newMemmsWorkOrder.setNeedMemmsComplete("N");
                    } else {
                        newMemmsWorkOrder.setNeedMemmsComplete("Y");
                    }
                    newMemmsWorkOrder.setWoSavedToEam("No");
                    newMemmsWorkOrder.setWorkOrderStatus(Unattended.getDisplayValue());
                    newMemmsWorkOrder.setWorkOrderCreationBy(name);
                    newMemmsWorkOrder.setWorkOrderCreationDateTime(currentDate);
                    newMemmsWorkOrder.setLastUpdatedBy(name);
                    newMemmsWorkOrder.setLastUpdateDateTime(currentDate);
                    newMemmsWorkOrder.setWorkOrderVersion(0);
                    toBeSavedMemms.add(newMemmsWorkOrder);

                    log.info("New work order created for work order number {}.", eamWorkOrder.getWorkOrderNumber());
                } else {
                    log.info("No MEMMS equipment found for asset number {}.", eamWorkOrder.getAssetNumber());
                }
            } else {
                if(!ObjectUtils.isEmpty(maintVendor) && "YES".equalsIgnoreCase(maintVendor.getVendorGs1()) ){
                    if(Complete.getDisplayValue().equalsIgnoreCase(eamWorkOrder.getWorkOrderStatus()) && (Arrays.asList(new String[]{Pending_Review.getDisplayValue(),Pending_Submit.getDisplayValue(), Pending_Resubmit.getDisplayValue()})).contains(memmsWorkOrder.getWorkOrderStatus())){
                        copyCompletionRelatedField(eamWorkOrder, memmsWorkOrder);
                        memmsWorkOrder.versionIncrement();
                        memmsWorkOrder.setNeedMemmsComplete("N");
                        memmsWorkOrder.setWorkOrderStatus(Pending_Review.getDisplayValue());
                        toBeSavedMemms.add(memmsWorkOrder);
                    }
                }
            }
        }

        if (!toBeSavedMemms.isEmpty()) {
            log.info("Saving {} new work orders to the database.", toBeSavedMemms.size());
            memmsWorkOrderRepository.saveAll(toBeSavedMemms);
            log.info("New work orders saved successfully.");
        } else {
            log.info("No new work orders to save.");
        }
    }

    private void copyCompletionRelatedField(EamWorkOrder eamWorkOrder, MemmsWorkOrder memmsWorkOrder) {
        String name = "System";
        Date now = new Date();

        memmsWorkOrder.setVendorReferenceNumber(eamWorkOrder.getVendorReferenceNumber());
        memmsWorkOrder.setServiceReportReference(eamWorkOrder.getServiceReportReference());
        memmsWorkOrder.setFailureSymptomCode(eamWorkOrder.getFailureSymptomCode());
        memmsWorkOrder.setFailureCauseCode(eamWorkOrder.getFailureCauseCode());
        memmsWorkOrder.setRepairResolutionCode(eamWorkOrder.getRepairResolutionCode());
        memmsWorkOrder.setPmScheduledDateTime(eamWorkOrder.getPmScheduledDateTime());
        memmsWorkOrder.setAttendanceDateTime(eamWorkOrder.getAttendanceDateTime());
        memmsWorkOrder.setEquipReceivedDateTime(eamWorkOrder.getEquipReceivedDateTime());
        memmsWorkOrder.setPmCompletionDateTime(eamWorkOrder.getPmCompletionDateTime());
        memmsWorkOrder.setSparePartCost(eamWorkOrder.getSparePartCost());
        memmsWorkOrder.setLabourCost(eamWorkOrder.getLabourCost());
        memmsWorkOrder.setTechnicianName(eamWorkOrder.getTechnicianName());
        memmsWorkOrder.setWorkOrderCompletedBy(eamWorkOrder.getWorkOrderCompletedBy());
        memmsWorkOrder.setResultAndActionTaken(eamWorkOrder.getResultAndActionTaken());
        memmsWorkOrder.setDisinfectionStatus(eamWorkOrder.getDisinfectionStatus());
        memmsWorkOrder.setCallReceivedDateTime(eamWorkOrder.getCallReceivedDateTime());
        memmsWorkOrder.setPmNonComplianceReason(eamWorkOrder.getPmNonComplianceReason());
        memmsWorkOrder.setCmReinstatementDateTime(eamWorkOrder.getCmReinstatementDateTime());
        memmsWorkOrder.setEquipmentCondition(eamWorkOrder.getEquipmentCondition());
        memmsWorkOrder.setSparePartDescription(eamWorkOrder.getSparePartDescription());
        memmsWorkOrder.setAdditionalMaterialCost(eamWorkOrder.getAdditionalMaterialCost());
        memmsWorkOrder.setAdditionalLabourCost(eamWorkOrder.getAdditionalLabourCost());
        memmsWorkOrder.setAdditionalMaterialDescription(eamWorkOrder.getAdditionalMaterialDescription());
//        memmsWorkOrder.setWorkOrderCreationDateTime(now);
        memmsWorkOrder.setWorkOrderCreationBy(name);
        memmsWorkOrder.setLastUpdateDateTime(now);
        memmsWorkOrder.setLastUpdatedBy(name);
        memmsWorkOrder.setEAMCompleted(eamWorkOrder.getEAMCompleted());
    }

    public List<ErpMemmsWoItem>  convertEamToErpMemmsWoItem(List<EamWorkOrder> dbRecord){
        List<ErpMemmsWoItem> webServiceInput = new ArrayList<>();
        if(!ObjectUtils.isEmpty(dbRecord))
            for(EamWorkOrder eWO : dbRecord){
                ErpMemmsWoItem inputItem = new ObjectMapper().convertValue(eWO, ErpMemmsWoItem.class);
                inputItem.setATTENDANCE_DT(eWO.getAttendanceDateTime());
                inputItem.setCM_BKDN_DT(eWO.getCmBreakdownDateTime());
                inputItem.setCM_REINSTMT_DT(eWO.getCmReinstatementDateTime());
                inputItem.setEQUIP_RECEIVED_DT(eWO.getEquipReceivedDateTime());
                inputItem.setPM_SCHEDULE_DT(eWO.getPmScheduledDateTime());
                inputItem.setPM_COMPLETION_DT(eWO.getPmCompletionDateTime());
                inputItem.setVENDOR_CALL_RECEIVED_DT(eWO.getCallReceivedDateTime());
                inputItem.setWORK_ORDER_STATUS(EamWorkOrderStatus.Complete.getDisplayValue());
                webServiceInput.add(inputItem);
            }
        return webServiceInput;
    }
    public List<ErpMemmsWoItem>  convertToErpMemmsWoItem(List<MemmsWorkOrder> dbRecord){
        List<ErpMemmsWoItem> webServiceInput = new ArrayList<>();
        if(!CollectionUtils.isEmpty(dbRecord))
            for(MemmsWorkOrder eWO : dbRecord){
                ErpMemmsWoItem inputItem = new ObjectMapper().convertValue(eWO, ErpMemmsWoItem.class);
                inputItem.setATTENDANCE_DT(eWO.getAttendanceDateTime());
                inputItem.setCM_BKDN_DT(eWO.getCmBreakdownDateTime());
                inputItem.setCM_REINSTMT_DT(eWO.getCmReinstatementDateTime());
                inputItem.setEQUIP_RECEIVED_DT(eWO.getEquipReceivedDateTime());
                inputItem.setPM_SCHEDULE_DT(eWO.getPmScheduledDateTime());
                inputItem.setPM_COMPLETION_DT(eWO.getPmCompletionDateTime());
                inputItem.setVENDOR_CALL_RECEIVED_DT(eWO.getCallReceivedDateTime());
                inputItem.setWORK_ORDER_STATUS(EamWorkOrderStatus.Complete.getDisplayValue());
                webServiceInput.add(inputItem);
            }
        return webServiceInput;
    }

}
