package ha.org.hk.memms.controller;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import ha.org.hk.memms.annotation.AuthCheck;
import ha.org.hk.memms.constant.ErrorMessage;
import ha.org.hk.memms.constant.RolesConstant;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.Document;
import ha.org.hk.memms.pojo.vo.Attachment;
import ha.org.hk.memms.pojo.vo.DocumentDetails;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.TransferInfo;
import ha.org.hk.memms.pojo.vo.request.DocumentUpdateRequest;
import ha.org.hk.memms.service.DocumentService;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;



@Slf4j
@RestController
@RequestMapping("/document")
public class DocumentController extends BaseController {

    @Value("${memms.smb.isEnable:}")
    private String isSMBEnable;
    @Autowired
    private DocumentService documentService;

    @GetMapping()
    public Result getDocument(@RequestParam(value = "id") Integer id) {

        DocumentDetails document = documentService.getDocumentDetails(id);

        return Result.success(document);
    }

    @PostMapping()
    @AuthCheck(roles = RolesConstant.UPLOADER)
    public Result createDocumentByAPI(Integer mbmId, String type, String fileIdentifier, String remark, String version, @RequestParam(value = "publishDate",required = false) Date publishDate, MultipartFile file) throws IOException {
        return createDocument(mbmId, type, fileIdentifier, remark, version, publishDate, file);
    }
    @PostMapping("/server")
    public Result createDocumentByServer(Integer mbmId, String type, String fileIdentifier, String remark, String version, @RequestParam(value = "publishDate",required = false) Date publishDate, MultipartFile file) throws IOException {
        Map<String, Object> userMap = new HashMap<String, Object>();
        userMap.put("corpId","CRONJOB");
        userMap.put("name","SYSTEM CRONJOB");
        userMap.put("displayName","SYSTEM CRONJOB");
        userMap.put("role","Uploader");
        userMap.put("email","CRONJOB");
        ThreadLocalUtil.set(userMap);
        return createDocument(mbmId, type, fileIdentifier, remark, version, publishDate, file);
    }

    public Result createDocument(Integer mbmId, String type, String fileIdentifier, String remark, String version, Date publishDate, MultipartFile file) throws IOException {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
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

            if("Y".equalsIgnoreCase(isSMBEnable))
                documentService.sMBCreateDocument(document, file);
            else
                documentService.createDocument(document, file);

        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }finally {
            if(inputStream != null)
                inputStream.close();
        }
        return Result.success();
    }

    @PutMapping()
    @AuthCheck(roles = RolesConstant.UPLOADER)
    public Result updateDocument(@RequestBody DocumentUpdateRequest docUpdateReq) {
        try {
            Document document = new ObjectMapper().convertValue(docUpdateReq, Document.class);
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
            documentService.deleteDocument(id);
        } catch (GenericException e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }
        return Result.success();
    }

    @GetMapping("/download")
    public void downloadDocument(@RequestParam(value = "id") Integer id, HttpServletResponse response) {
        Attachment attachment = null;
        try {
            if("Y".equalsIgnoreCase(isSMBEnable))
                documentService.sMBDownloadDocumentAsStream(id, response);
            else
                documentService.downloadDocument(id, response);

        } catch (GenericException e) {
            log.error(e.getMessage());
        }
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
//    @PostMapping("/transfer")
//    public Result fileMigration(@RequestHeader String authorization, @ModelAttribute TransferInfo requestInputBody){
//        try {
//
//            Boolean exist = documentService.sMBTransfer(authorization, requestInputBody);
//            if (exist) {
//                return Result.error(ErrorMessage.SAME_RECORD);
//            } else {
//                return Result.success();
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage());
//            throw new RuntimeException(e);
//        }
//    }

//    @PostMapping("/batch/transfer")
//    public Result fileMigrationByList(@RequestHeader String authorization, MultipartFile updateList) throws InterruptedException, GenericException {
//
//
//        try{
//            XSSFWorkbook wb  = new XSSFWorkbook(updateList.getInputStream());
//            XSSFSheet ws = wb.getSheetAt(0);
//            updateList.getInputStream().close();
//            CompletableFuture.runAsync(() ->
//            {
//                try {
//                    System.out.println("Start run");
//                    documentService.batchFileTransfer(authorization,ws);
//                    System.out.println("End run");
//                } catch (IOException e) {
//                    System.out.println(e.getMessage());
//                    throw new RuntimeException(Arrays.toString(e.getStackTrace()));
//                } catch (GenericException ex) {
//                    System.out.println(ex.getMessage());
//                    throw new RuntimeException(ex);
//                } catch (RuntimeException e){
//                    System.out.println(e.getMessage());
//                } catch (InterruptedException e) {
//                    System.out.println(e.getMessage());
//                    throw new RuntimeException(e.getMessage());
//                } catch (ParseException e) {
//                    System.out.println(e.getMessage());
//                    throw new RuntimeException(e.getMessage());
//                }
//            });
//
//        }catch(Exception e){
//           System.out.println(e.getMessage());
//           throw new GenericException(e.getMessage());
//        }
//        return Result.success();
//    }
}
