package ha.org.hk.memms.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import ha.org.hk.memms.annotation.AuthCheck;
import ha.org.hk.memms.constant.ErrorMessage;
import ha.org.hk.memms.constant.RolesConstant;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.Document;
import ha.org.hk.memms.pojo.entity.ERPErrorLog;
import ha.org.hk.memms.pojo.entity.ErrorLog;
import ha.org.hk.memms.pojo.vo.Attachment;
import ha.org.hk.memms.pojo.vo.DocumentDetails;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.repository.ERPErrorLogRepository;
import ha.org.hk.memms.repository.ErrorLogRepository;
import ha.org.hk.memms.service.DocumentService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;


@Slf4j
@RestController
@RequestMapping("/docTest")
public class DocumentTestController extends BaseController {

    @Autowired
    private DocumentService documentService;
    @Autowired
    private ERPErrorLogRepository erpErrorLogRepository;
    @Autowired
    private ErrorLogRepository errorLogRepository;
    @GetMapping()
    public Result getDocument(@RequestParam(value = "id") Integer id) {

        DocumentDetails document = documentService.getDocumentDetails(id);

        return Result.success(document);
    }
    @PostMapping("/errorLog/erp/all")
    public List<ERPErrorLog> getAllErpErrorLog(){
        return erpErrorLogRepository.findAll();
    }
    @PostMapping("/errorLog/erp/clear")
    public Result clearErpErrorLog(){
        try{
            erpErrorLogRepository.deleteAll();
        }catch(Exception e){
            return Result.error(e.toString());
        }
        return Result.success("Clear error log");
    }
    @PostMapping("/errorLog/all")
    public List<ErrorLog> getAllErrorLog(){
        return errorLogRepository.findAll();
    }
    @PostMapping("/errorLog/clear")
    public Result clearErrorLog(){
        try{
            errorLogRepository.deleteAll();
        }catch(Exception e){
            return Result.error(e.toString());
        }
        return Result.success("Clear error log");
    }

    @PostMapping("/forwarder")
    public Result routeAPI(@RequestHeader Map<String, String> headerMap, @RequestParam String url, @RequestBody JSONObject payload ){
        headerMap.remove("content-length");
        headerMap.remove("host");
//        try{
//            System.out.println("header: "+ headerMap);
//            System.out.println("payload: "+ payload);
//            HttpHeaders headers = new HttpHeaders();
//            headerMap.forEach( (key, value)->{
//                headers.set(key,value);
//            });
//
//            RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
//            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);
//            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
//            return Result.success(response.getBody());
//
//        }catch(Exception e){
//            return Result.error(e.getMessage());
//        }
        OkHttpClient client = new OkHttpClient().newBuilder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
        okhttp3.MediaType JSON = okhttp3.MediaType.parse("application/json");
        okhttp3.RequestBody body = okhttp3.RequestBody.create(payload.toString(),JSON);
        try{
            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .headers(Headers.of(headerMap))
                    .build();

            Call call = client.newCall(request);
            Response response = call.execute();
            String jsonData = response.body().string();
            if (response.code() == 200){
                try{
                    return Result.success(JSONObject.parseObject(jsonData));
                }catch (Exception e){
                    try{
                        JSONArray result = JSONArray.parseArray(jsonData);
                        return Result.success(result);
                    }catch (Exception ex){
                        return Result.success(jsonData);
                    }
                }
            } else
                return Result.error(jsonData);

        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }
    @PostMapping("/erpEam")
    public Result testAPI (){
        Map<String, Object> testInput= new HashMap<String, Object>();
        Map<String, Object> xxeamItemMbmInfoInput = new HashMap<String, Object>();
        Map<String, String> restHeader= new HashMap<String, String>();
        restHeader.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/XXEAMmemms/header");
        restHeader.put("NLSLanguage", "AMERICAN");
        restHeader.put("RespApplication", "ICX");
        restHeader.put("Responsibility", "PREFERENCES");
        restHeader.put("SecurityGroup", "STANDARD");
        xxeamItemMbmInfoInput.put("RESTHeader",restHeader);
        xxeamItemMbmInfoInput.put("InputParameters",new HashMap<String, String>());
        xxeamItemMbmInfoInput.put("@xmlns", "http://xmlns.oracle.com/apps/eam/rest/XXEAMmemms/xxeam_item_mbm_info/");
        testInput.put("XXEAM_ITEM_MBM_INFO_Input",xxeamItemMbmInfoInput);

        try{
            System.out.println();
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth("XXEAM_MEMMS_WS_SUPPORT","welcome123");
            headers.set("x-gateway-apikey", "70633c47-9164-4596-8d98-0a3305949bc1");
//            headers.set("x-api-key", "k2L4ivVGb72Qif2pYcudp1epoywzG8th7ef0nqdkSIT");
            headers.setContentType(MediaType.APPLICATION_JSON);
            // Set Content Type to multipart/form-data
            RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());

            // POST form data
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(testInput, headers);
//            ResponseEntity<String> response = restTemplate.exchange("http://localhost:3004/sit/api/calendar/event/get", HttpMethod.POST, requestEntity, String.class);
            ResponseEntity<String> response = restTemplate.exchange("https://apim-gateway-dev.serverdev.hadev.org.hk:8443/gateway/erp-eam-eamItemMBMEnquiry/v1/XXEAMmemms/xxeam_item_mbm_info/", HttpMethod.POST, requestEntity, String.class);
           return Result.success(response.getBody());

        }catch(Exception e){
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/getLatestDoc")
    public Result getDoc(){
        Document result = documentService.getLatestDoc();
        return Result.success(result);
    }

    @PostMapping("/checkConnection")
    public Result checkConnection(Integer mbmId, String type, String fileIdentifier, String remark, String version, @RequestParam(value = "publishDate",required = false) Date publishDate, MultipartFile file) throws GenericException {
        Document document = new Document();
        document.setMbmId(mbmId);
        document.setType(type);
        document.setFileIdentifier(fileIdentifier);
        document.setRemark(remark);
        document.setVersion(version);
        document.setPublishDate(publishDate);
        int connection_code =  documentService.testConnection(document, file);
        return Result.error(
                "Connection Code: " + connection_code
        );
    }


    @PostMapping("/create")
    @AuthCheck(roles = RolesConstant.UPLOADER)
    public Result createDocument(Integer mbmId, String type, String fileIdentifier, String remark, String version, @RequestParam(value = "publishDate",required = false) Date publishDate, MultipartFile file) {

        try (InputStream inputStream = file.getInputStream()) {

//            int scanResult = clamavServer.scan(inputStream);
//            if (scanResult != 0) {
//                return Result.error(ErrorMessage.VIRUS_FOUND);
//            }

            Boolean exist = documentService.preCheckDocument(mbmId, fileIdentifier);
            if (exist) {
                return Result.error(ErrorMessage.SAME_RECORD);
            }

            Document document = new Document();
            document.setMbmId(mbmId);
            document.setType(type);
            document.setFileIdentifier(fileIdentifier);
            document.setRemark(remark);
            document.setVersion(version);
            document.setPublishDate(publishDate);

            documentService.sMBCreateDocument(document, file);
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }
        return Result.success();
    }

    @PutMapping()
    @AuthCheck(roles = RolesConstant.UPLOADER)
    public Result updateDocument(@RequestBody Document document) {
        try {
            documentService.updateDocument(document);
        } catch (GenericException e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }
        return Result.success();
    }

    @DeleteMapping()
    @AuthCheck(roles = RolesConstant.UPLOADER)
    public Result deleteDocument(@RequestParam(value = "id") Integer id) {
        try {
            documentService.sMBDownloadDocument(id);
        } catch (GenericException e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }
        return Result.success();
    }

    @GetMapping("/download")
    public Result<Attachment> downloadDocument(@RequestParam(value = "id") Integer id) {
        Attachment attachment = null;
        try {
            attachment = documentService.sMBDownloadDocument(id);
        } catch (GenericException e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }
        return Result.success(attachment);
    }

    @GetMapping("/pre-check")
    public Result preCheckDocument(@RequestParam(value = "mbmId") Integer mbmId, @RequestParam(value = "fileIdentifier") String fileIdentifier) {
        try {
            Boolean exist = documentService.preCheckDocument(mbmId, fileIdentifier);
            if (exist) {
                return Result.error(ErrorMessage.SAME_RECORD);
            } else {
                return Result.success();
            }
        } catch (GenericException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/testData")
    public JSONObject getTestData() throws IOException {
        List<JSONObject> testData = new ArrayList<>();
        testData.add(JSON.parseObject("{ \"test\": \" test1\"}"));
        testData.add(JSON.parseObject("{ \"test\": \" test2\"}"));
        File file = new File("C:\\Users\\charliechan\\Desktop\\response.json");

        String content = FileUtils.readFileToString(file, "UTF-8");

        JSONObject testData2 = JSON.parseObject(content);

        return testData2;
    }
}
