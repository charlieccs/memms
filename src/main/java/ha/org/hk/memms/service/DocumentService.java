package ha.org.hk.memms.service;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import ha.org.hk.memms.component.SmbServer;
import ha.org.hk.memms.constant.DocumentStatusEnum;
import ha.org.hk.memms.constant.ErrorMessage;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.*;
import ha.org.hk.memms.pojo.entity.QDocument;
import ha.org.hk.memms.pojo.entity.QItem;
import ha.org.hk.memms.pojo.entity.QMBM;
import ha.org.hk.memms.pojo.vo.Attachment;
import ha.org.hk.memms.pojo.vo.DocumentDetails;
import ha.org.hk.memms.pojo.vo.TransferInfo;
import ha.org.hk.memms.repository.DocumentRepository;
import ha.org.hk.memms.repository.ErrorLogRepository;
import ha.org.hk.memms.utils.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class DocumentService {

    @Autowired
    private JPAQueryFactory queryFactory;
    @PersistenceContext
    private EntityManager entityManager;
    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private ErrorLogRepository errorLogRepository;
    @Autowired
    private AuthService authService;
    @Autowired
    private SmbServer smbServer;


    public DocumentDetails getDocumentDetails(Integer id) {
        QMBM qmbm = QMBM.mBM;
        QItem qItem = QItem.item;
        QDocument qDocument = QDocument.document;

        JPAQuery query = new JPAQuery<>(entityManager)
                .select(Projections.bean(DocumentDetails.class,
                                qDocument.id,
                                qDocument.type,
                                qDocument.version,
                                qDocument.publishDate,
                                qDocument.remark,
                                qDocument.fileName,
//                        qDocument.filePath,
                                qDocument.fileIdentifier,
                                qDocument.status,
                                qDocument.createdBy,
                                qDocument.createdDTM,
                                qDocument.modifiedBy,
                                qDocument.modifiedDTM,
                                qDocument.uploadBy,
                                qDocument.uploadDate,
                                qDocument.mbmId,
                                qItem.description,
                                qItem.riskLevel,
                                qmbm.manufacturer,
                                qmbm.brand,
                                qmbm.model)
                )
                .from(qDocument)
                .leftJoin(qmbm).on(qmbm.id.eq(qDocument.mbmId))
                .leftJoin(qItem).on(qmbm.itemCode.eq(qItem.itemCode))
                .where(qDocument.id.eq(id),
                        qDocument.status.eq(DocumentStatusEnum.ACTIVE.getValue())
                );
        DocumentDetails documentDetails = (DocumentDetails) query.fetchFirst();
        return documentDetails;
    }


    @Transactional(rollbackFor = Exception.class)
    public void createDocument(Document document, MultipartFile multipartFile) throws GenericException {

        // upload file
//        String fileName = multipartFile.getOriginalFilename();
//        String filePath = "/" + fileName;
//        try {
//            // sit upload file
//            ClassPathResource resource = new ClassPathResource("static");
//            String path = resource.getFile().getAbsolutePath();
//            //upload file to local server
//            String testPath = path + File.separator + fileName;


//            File file = new File(File.separator + fileName);
//            multipartFile.transferTo(file);
//            document.setFileName(fileName);
//            document.setFilePath(file.getAbsolutePath());
//            updateBasicInfo(document);
//            document.setStatus(DocumentStatusEnum.ACTIVE.getValue());
//            documentRepository.save(document);
//        } catch (Exception e) {
//            throw new GenericException(e.getMessage());
//        }
    }

    public int testConnection (Document document, MultipartFile multipartFile) throws GenericException{
        String fileName = multipartFile.getOriginalFilename();
        String filePath = fileName;

        return smbServer.checkConnection(filePath, multipartFile);
    }
    @Transactional(rollbackFor = Exception.class)
    public void sMBCreateDocument(Document document, MultipartFile multipartFile) throws GenericException {

        MBM mbmRecord = getMbmRecord(document.getMbmId());
        if(ObjectUtils.isEmpty(mbmRecord)){
            throw new GenericException(ErrorMessage.MBM_NOT_FOUND);
        }
        if (ObjectUtils.isEmpty(mbmRecord.getItemCode())){
            throw new GenericException(ErrorMessage.ITEM_CODE_NOT_FOUND);
        }
        UUID uuid = UUID.randomUUID();
                // upload file
        String fileName = multipartFile.getOriginalFilename();
        String filePath = mbmRecord.getItemCode()+ "\\" + uuid + "\\" + fileName;
        try {

//             upload file to SMB server

            Boolean isUpload = smbServer.uploadFile(filePath, multipartFile);
            if (Boolean.FALSE.equals(isUpload)) {
                throw new GenericException(ErrorMessage.FILE_UPLOAD_FAILURE);
            }
            document.setFileName(fileName);
            document.setFilePath(filePath);
            updateBasicInfo(document);
            document.setStatus(DocumentStatusEnum.ACTIVE.getValue());
            documentRepository.save(document);
        } catch (Exception e) {
            throw new GenericException(e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDocument(Document document) throws GenericException {
        Document doc = getDocument(document.getId());
        if (doc != null) {
            updateBasicInfo(doc);
            doc.setType(document.getType());
            doc.setVersion(document.getVersion());
            doc.setPublishDate(document.getPublishDate());
            doc.setRemark(document.getRemark());
            documentRepository.save(doc);
        } else {
            throw new GenericException(ErrorMessage.DOCUMENT_NOT_FOUND);
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Integer id) throws GenericException {
        Document document = getDocument(id);
        if (document != null) {
            document.setStatus(DocumentStatusEnum.INACTIVE.getValue());
            updateBasicInfo(document);
            documentRepository.save(document);
        } else {
            throw new GenericException(ErrorMessage.DOCUMENT_NOT_FOUND);
        }
    }

    public void downloadDocument(Integer id, HttpServletResponse response) throws GenericException {

        Document document = getDocument(id);
        if (document != null) {
            String fileName = document.getFileName();
            String filePath = document.getFilePath();

            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            // download from local drive
            FileInputStream inputStream = null;
            try {
                File file = new File(filePath);
                if (!file.exists()) {
                    throw new GenericException(ErrorMessage.DOCUMENT_NOT_FOUND);
                }
                inputStream = new FileInputStream(file);
                byte[] buffer = new byte[8192];
                int n;
                while ((n = inputStream.read(buffer)) != -1) {
                    response.getOutputStream().write(buffer, 0, n);
                }
                response.flushBuffer();
            } catch (Exception e) {
                throw new GenericException(e.getMessage());
            } finally {
                if (inputStream != null) {
                    try{
                        inputStream.close();
                    }catch (Exception ignored){}
                }
            }

        } else {
            throw new GenericException(ErrorMessage.DOCUMENT_NOT_FOUND);
        }
    }
    public Attachment sMBDownloadDocument(Integer id) throws GenericException {

        Document document = getDocument(id);
        if (document != null) {
            String fileName = document.getFileName();
            String filePath = document.getFilePath();

//             download from SMB server
            try {
                byte[] fileContent = smbServer.downloadFile(filePath);
                Attachment attachment = new Attachment(fileName, fileContent);
                return attachment;
            } catch (Exception e) {
                throw new GenericException(e.getMessage());
            }

        } else {
            throw new GenericException(ErrorMessage.DOCUMENT_NOT_FOUND);
        }
    }

    public void sMBDownloadDocumentAsStream(Integer id, HttpServletResponse response) throws GenericException {

        Document document = getDocument(id);
        if (document != null) {
            String fileName = document.getFileName();
            String filePath = document.getFilePath();

//             download from SMB server
            try {
               smbServer.downloadFileAsStream(filePath, response);
            } catch (Exception e) {
                throw new GenericException(e.getMessage());
            }

        } else {
            throw new GenericException(ErrorMessage.DOCUMENT_NOT_FOUND);
        }
    }
    public Boolean preCheckDocument(Integer mbmId, String fileIdentifier) throws GenericException {
        QDocument qDocument = QDocument.document;
        Boolean exist = false;

        List<Document> documents = queryFactory.selectFrom(qDocument).where(
                qDocument.mbmId.eq(mbmId),
                qDocument.fileIdentifier.eq(fileIdentifier),
                qDocument.status.eq(DocumentStatusEnum.ACTIVE.getValue())
        ).fetch();

        if (documents.size() > 0) {
            exist = true;
        }

        return exist;
    }

    public Document getDocument(Integer id) {
        QDocument qDocument = QDocument.document;
        return queryFactory.selectFrom(qDocument).where(
                qDocument.id.eq(id),
                qDocument.status.eq(DocumentStatusEnum.ACTIVE.getValue())
        ).fetchOne();
    }

    public MBM getMbmRecord(Integer id) {
        QMBM qMBM = QMBM.mBM;
        return  queryFactory.selectFrom(qMBM).where(
                qMBM.id.eq(id)
        ).fetchOne();
    }

    public int getMbmId(String manufacturer, String brand, String model) throws GenericException {
        QMBM qMBM = QMBM.mBM;
        MBM record = queryFactory.selectFrom(qMBM).where(
                qMBM.manufacturer.eq(manufacturer),
                qMBM.brand.eq(brand),
                qMBM.model.eq(model)
        ).fetchFirst();

        if (ObjectUtils.isEmpty(record))
            throw new GenericException(ErrorMessage.MBM_NOT_FOUND);
        else
            return record.getId();
    }

    public Document getLatestDoc(){
        QDocument document = QDocument.document;
        return queryFactory.selectFrom(document).orderBy(document.uploadDate.desc()).fetchFirst();
    }
//    public Boolean sMBTransfer(String authorization,TransferInfo smbTransferInfo) throws IOException, GenericException {
//        String oldFilePath = smbTransferInfo.getOldFilePath();
//        String fileName = oldFilePath.substring(oldFilePath.lastIndexOf("\\"));
//        smbTransferInfo.setMbmId(getMbmId(smbTransferInfo.getManufacturer(),smbTransferInfo.getBrand(),smbTransferInfo.getModel()));
//        return smbServer.fileTransfer(authorization, smbTransferInfo, fileName);
//    }
    private void updateBasicInfo(Document document) {
        if (CommonUtil.isEmpty(document.getUploadBy())) {
            document.setUploadBy(authService.getUserInfo().getDisplayName());
            document.setUploadDate(new Date());
        }
        if (CommonUtil.isEmpty(document.getCreatedBy())) {
            document.setCreatedBy(authService.getUserInfo().getCorpId());
            document.setCreatedDTM(new Date());
        }
        document.setModifiedBy(authService.getUserInfo().getCorpId());
        document.setModifiedDTM(new Date());
    }

//    public void batchFileTransfer(String authorization, XSSFSheet ws) throws IOException, GenericException, InterruptedException, ParseException {
//
//        Iterator rowIterator = ws.rowIterator();
//        Iterator cellIterator = ws.getRow(0).cellIterator();
//        int count = 0;
//        int colCount = 0;
//        int BRAND = 0, MANUFACTURER = 0, MODEL = 0, FILE_LOCATION = 0, OM = 0, SM = 0, CHECKLIST = 0, OTHER = 0, DOCUMNENT_VERSION = 0, PUBLISH_DATE = 0, CONVERTED_PUBLISH_DATE=0;
//        String batchUUID = UUID.randomUUID().toString();
//        List<ErrorLog> errorLogBatch = new ArrayList<>();
//        // Find the column number by column name
//        while(cellIterator.hasNext()){
//            XSSFCell column = (XSSFCell) cellIterator.next();
//            String columnName = column.getStringCellValue();
//            switch (columnName){
//                case "Brand":
//                    BRAND = colCount;
//                    break;
//                case "Model":
//                    MODEL = colCount;
//                    break;
//                case "Manufacturer":
//                    MANUFACTURER = colCount;
//                    break;
//                case "File_Location":
//                    FILE_LOCATION = colCount;
//                    break;
//                case "OM":
//                    OM = colCount;
//                    break;
//                case "SM":
//                    SM = colCount;
//                    break;
//                case "Checklist":
//                    CHECKLIST = colCount;
//                    break;
//                case "Other":
//                    OTHER = colCount;
//                    break;
//                case "Document_version":
//                    DOCUMNENT_VERSION = colCount;
//                    break;
//                case "Publish_Date(DD / MM / YYYY)":
//                    PUBLISH_DATE = colCount;
//                    break;
//                case "Converted Publish Date":
//                    CONVERTED_PUBLISH_DATE = colCount;
//                    break;
//                default:
//                    break;
//            }
//            colCount++;
//        }
//        while(rowIterator.hasNext()){
//            XSSFRow row = (XSSFRow) rowIterator.next();
//            if (count == 0){
//                count++;
//                continue;
//            }
//
//            if (ObjectUtils.isEmpty(row.getCell(FILE_LOCATION)))
//                System.out.println("check");
//            TransferInfo requestBody = new TransferInfo(
//                    row.getCell(BRAND).getStringCellValue(),
//                    row.getCell(MODEL).getStringCellValue(),
//                    row.getCell(MANUFACTURER).getStringCellValue(),
//                    getType((int) row.getCell(OM).getNumericCellValue(), (int) row.getCell(SM).getNumericCellValue(), (int) row.getCell(CHECKLIST).getNumericCellValue(), (int) row.getCell(OTHER).getNumericCellValue()),
//                    row.getCell(FILE_LOCATION).getStringCellValue()
//            );
//
//            if ( !ObjectUtils.isEmpty(row.getCell(CONVERTED_PUBLISH_DATE)) )
//                requestBody.setPublishDate(row.getCell(CONVERTED_PUBLISH_DATE).getDateCellValue());
//            if ( !ObjectUtils.isEmpty(row.getCell(DOCUMNENT_VERSION)) )
//                requestBody.setVersion(row.getCell(DOCUMNENT_VERSION).getStringCellValue());
//
//            try{
//                CompletableFuture <Void> executionFuture = CompletableFuture.runAsync(() -> {
//                    try {
//                        System.out.println("Start");
//                        sMBTransfer(authorization, requestBody);
//                        System.out.println("End");
//                    } catch (IOException | GenericException e) {
//                        throw new RuntimeException(e);
//                    }
//                });
//                executionFuture.join();
//            }catch(Exception e){
//                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                String date = formatter.format(new Date());
//                ErrorLog errorLog = new ErrorLog();
//                errorLog.setBatchUUID(batchUUID);
//                errorLog.setRowNo(String.valueOf(count+1));
//                errorLog.setErrorMessage(e.getMessage());
//                errorLog.setDateTime(date);
//                errorLog.setOldFilePath(requestBody.getOldFilePath());
//                errorLog.setTransferInfo(requestBody.toString());
//                errorLogBatch.add(errorLog);
//                System.out.println(errorLog);
//                errorLogRepository.save(errorLog);
////                e.printStackTrace();
//            }finally {
//                System.gc();
//                Thread.sleep(2000);
//            }
//
//            if(count%1000 == 0 || !rowIterator.hasNext()){
//                errorLogRepository.saveAll(errorLogBatch);
//                errorLogBatch.clear();
//            }
//            count++;
//        }
//
//    }

    private String getType(int om, int sm, int checklist, int other) {
        String type = "";
        if (om>0)
            type += "OM";
        if(sm>0){
            if(!type.isEmpty())
                type+=",";
            type+="SM";
        }
        if(checklist>0){
            if(!type.isEmpty())
                type+=",";
            type+="PM Checklist";
        }
        if(other>0){
            if(!type.isEmpty())
                type+=",";
            type+="Others";
        }
        return type;
    }
}
