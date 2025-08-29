package ha.org.hk.memms.component;

import com.alibaba.fastjson.JSONObject;
import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.msfscc.FileAttributes;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2CreateOptions;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.smbj.SMBClient;
import com.hierynomus.smbj.SmbConfig;
import com.hierynomus.smbj.auth.AuthenticationContext;
import com.hierynomus.smbj.connection.Connection;
import com.hierynomus.smbj.session.Session;
import com.hierynomus.smbj.share.DiskShare;
import com.hierynomus.smbj.share.File;
import ha.org.hk.memms.constant.ErrorMessage;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.vo.FileInfo;
import ha.org.hk.memms.pojo.vo.TransferInfo;
import ha.org.hk.memms.utils.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.EnumSet;
import java.util.TimeZone;

@Component
@Slf4j
public class SmbServer implements HealthIndicator {

    @Value("${memms.smb.server.user:}")
    private String user;

    @Value("${memms.smb.server.password:}")
    private String password;

    @Value("${memms.smb.server.url:}")
    private String url;

    @Value("${memms.smb.server.domain:}")
    private String domain;

    @Value("${memms.smb.server.shareDir:}")
    private String shareDir;

    @Value("${memms.smb.server.fileDir:}")
    private String fileDir;
    @Value("${memms.smb.old.server.user:}")
    private String oldUser;

    @Value("${memms.smb.old.server.password:}")
    private String oldPassword;

    @Value("${memms.smb.old.server.url:}")
    private String oldUrl;

    @Value("${memms.smb.old.server.domain:}")
    private String oldDomain;

    @Value("${memms.smb.old.server.shareDir:}")
    private String oldShareDir;

    @Value("${memms.smb.old.server.fileDir:}")
    private String oldFileDir;

    @Value("${memms.svc.docCreate.url:}")
    private String docCreateUrl;

    private SMBClient smbClient;

    @PostConstruct
    public void init() {
        SmbConfig smbConfig = SmbConfig.builder().withMultiProtocolNegotiate(true).build();
        smbClient = new SMBClient(smbConfig);
    }


    public int checkConnection(String filePath, MultipartFile multipartFile){
        try (Connection connect = smbClient.connect(url)) {
            AuthenticationContext context = new AuthenticationContext(user, password.toCharArray(), domain);
            try (Session session = connect.authenticate(context)){
                try(DiskShare share = (DiskShare) session.connectShare(shareDir)){
                    if(ObjectUtils.isEmpty(share)){
                        return 3;
                    }
                    return 4;
                }catch (Exception e){
                    return 2;
                }

            }catch (Exception e){
                return 1;
            }
        }catch(Exception e){
            return 0;
        }
    }


    public Boolean uploadFile(String filePath, MultipartFile multipartFile) throws IOException {
        Boolean success = true;
        String remoteUrl = fileDir + "\\" + filePath;
        InputStream in = null;
        OutputStream out = null;
        try (Connection connect = smbClient.connect(url)) {
            AuthenticationContext context = new AuthenticationContext(user, password.toCharArray(), domain);
            Session session = connect.authenticate(context);

            try (DiskShare share = (DiskShare) session.connectShare(shareDir)) {
                log.info(share.getShareInformation().toString());
                if (Boolean.TRUE.equals(share.fileExists(remoteUrl))) {
                    success = false;
                    log.error("File already exist: {}", remoteUrl);
                }
                mkDir(share,remoteUrl);
                File openFile = share.openFile(
                        remoteUrl,
                        EnumSet.of(AccessMask.GENERIC_WRITE),
                        EnumSet.of(FileAttributes.FILE_ATTRIBUTE_NORMAL),
                        EnumSet.of(SMB2ShareAccess.FILE_SHARE_WRITE, SMB2ShareAccess.FILE_SHARE_READ),
                        SMB2CreateDisposition.FILE_CREATE,
                        EnumSet.of(SMB2CreateOptions.FILE_NON_DIRECTORY_FILE)
                );
                in = multipartFile.getInputStream();
                out = openFile.getOutputStream();
                CommonUtil.copyStream(in, out);
                out.flush();
                openFile.close();
            } catch (Exception e) {
                success = false;
                log.error("Upload file error [connect Share]: {}", e.getMessage());
            } finally {
                try {
                    if (in != null) {
                        in.close();
                    }
                    if (out != null) {
                        out.close();
                    }
                } catch (IOException e) {
                    success = false;
                    log.error("Close file error: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            success = false;
            log.error("Upload file error [smbserver connect]: {}", e.getMessage());
        }


        return success;
    }

    public boolean fileTransfer(String authorization, TransferInfo transferInfo, String fileName) throws GenericException, IOException {
        HttpHeaders headers = new HttpHeaders();
        // Set Content Type to multipart/form-data
        RestTemplate restTemplate = new RestTemplate(new SimpleClientHttpRequestFactory());
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("Authorization", authorization);
        FileInfo file = getFile(oldUrl, oldUser, oldPassword, oldDomain, oldShareDir ,oldFileDir, transferInfo.getOldFilePath());
        byte[] fileContent  = file.getFileContent();
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        try {
            // Put form data
            formData.add("mbmId", transferInfo.getMbmId());
            formData.add("type", transferInfo.getType());
            formData.add("fileIdentifier", file.getFileIdentifier());
//            formData.add("remark", transferInfo.getRemark());
            if (!ObjectUtils.isEmpty(transferInfo.getVersion()))
                formData.add("version",transferInfo.getVersion());
            if (!ObjectUtils.isEmpty(transferInfo.getPublishDate())){
                //03/16/2011 00:00:00
                String pattern = "MM/dd/yyyy HH:mm:ss";
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
                String publishDate = simpleDateFormat.format(transferInfo.getPublishDate());
                formData.add("publishDate", publishDate);
            }
            ByteArrayResource fileData = new ByteArrayResource(fileContent) {
                // This override is required because the default method returns null.
                @Override
                public String getFilename() {
                    return file.getFileName();
                }
            };
            formData.add("file", fileData);

            // POST form data
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(formData, headers);
            System.out.println("Transfer file: " + transferInfo.getOldFilePath());
            ResponseEntity<String> response = restTemplate.exchange(docCreateUrl, HttpMethod.POST, requestEntity, String.class);

            if (response.getStatusCode().is2xxSuccessful()){
                JSONObject responseJson = (JSONObject) JSONObject.parse(response.getBody());
                if (responseJson.getInteger("code") == 0){
                    System.out.println("Transfer failed !!");
                    System.out.println(responseJson.getString("message"));
                    throw new GenericException(responseJson.getString("message"));
                }
            }

            System.out.println(response);

        } catch (Exception e) {
            throw new GenericException(e.getMessage());
        }
        return false;
    }

    public byte[] downloadFile(String filePath) throws GenericException, IOException {
        byte[] fileContext = getFile(url, user, password, domain, shareDir, fileDir, filePath).getFileContent();
        return fileContext;
    }

    public void downloadFileAsStream(String filePath, HttpServletResponse response) throws GenericException, IOException {
        getFileAsStream(url, user, password, domain, shareDir, fileDir, filePath, response);
    }

    public void getFileAsStream(String tUrl, String tUser, String tPassword, String tDomain, String tShareDir, String tFileDir, String filePath, HttpServletResponse response) throws GenericException, IOException {
        String remoteUrl = tFileDir + "/" + filePath;
        if (ObjectUtils.isEmpty(filePath)){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "File Not Found");
            return;
        }

        if (filePath.split(tShareDir).length >1)
            remoteUrl =  filePath.split(tShareDir)[1].substring(1);
        Connection connect ;
        try {
            connect = smbClient.connect(tUrl);
            AuthenticationContext context = new AuthenticationContext(tUser, tPassword.toCharArray(), tDomain);
            Session session = connect.authenticate(context);
            File file = null;
            try (DiskShare share = (DiskShare) session.connectShare(tShareDir)) {

                if (Boolean.FALSE.equals(share.fileExists(remoteUrl))) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "File Not Found");
                    return;
                }
                file = share.openFile(
                        remoteUrl,
                        EnumSet.of(AccessMask.GENERIC_ALL),
                        null,
                        SMB2ShareAccess.ALL,
                        SMB2CreateDisposition.FILE_OPEN,
                        null
                );
                String fileName = file.getFileName().substring(file.getFileName().lastIndexOf("\\")+1);

                long size = file.getFileInformation()
                                .getStandardInformation()
                                .getEndOfFile();

                response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);

                InputStream in = null;
                try {
                    in = file.getInputStream();
                    byte[] buffer = new byte[64 * 1024];
                    int n;
                    long total = 0L;
                    long bytesSinceFlush = 0L;
                    final long FLUSH_EVERY = 4L * 1024 * 1024;

                    while ((n = in.read(buffer)) != -1) {
                        response.getOutputStream().write(buffer, 0, n);
                        total += n;
                        bytesSinceFlush += n;

                        if(bytesSinceFlush >= FLUSH_EVERY){
                            response.getOutputStream().flush();
                            bytesSinceFlush = 0L;
                        }
                    }

                    response.getOutputStream().flush();
                    response.flushBuffer();
                } finally {
                    safeClose(in);
                    safeClose(file);
                    safeClose(share);
                    safeClose(session);
                    safeClose(connect);
                    safeClose(response.getOutputStream());
                }

            } catch (Exception e) {
                log.error("session connect share error: {}" + e.getMessage());
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            }
        } catch (Exception e) {
            log.error("Connection error: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    public StreamingResponseBody convertToStreamingBody(File smbFile, DiskShare share, Session session, Connection connection){
        return new StreamingResponseBody() {
            @Override public void writeTo(OutputStream output) throws IOException {
                InputStream in = null;
                try {
                    in = smbFile.getInputStream();
                    // Java 8 copy loop
                    byte[] buffer = new byte[8192];
                    int n;
                    while ((n = in.read(buffer)) != -1) {
                        output.write(buffer, 0, n);
                    }
                    output.flush();
                } finally {
                    safeClose(in);
                    safeClose(smbFile);
                    safeClose(share);
                    safeClose(session);
                    safeClose(connection);
                }
            }
        };
    }

    private static void safeClose(AutoCloseable c) {
        if (c != null) try { c.close(); } catch (Exception ignored) {}
    }

    public FileInfo getFile(String tUrl, String tUser, String tPassword, String tDomain, String tShareDir, String tFileDir, String filePath) throws GenericException {
        InputStream in = null;
        String remoteUrl = tFileDir + "/" + filePath;
        if (filePath.split(tShareDir).length >1)
            remoteUrl =  filePath.split(tShareDir)[1].substring(1);
        Connection connect ;
        try {
            connect = smbClient.connect(tUrl);
            AuthenticationContext context = new AuthenticationContext(tUser, tPassword.toCharArray(), tDomain);
            Session session = connect.authenticate(context);
            File file = null;
            try (DiskShare share = (DiskShare) session.connectShare(tShareDir)) {

                if (Boolean.FALSE.equals(share.fileExists(remoteUrl))) {
                    throw new GenericException(ErrorMessage.FILE_NOT_FOUND +"["+ tShareDir +"\\"+remoteUrl+"]");
                }
                file = share.openFile(
                                remoteUrl,
                                EnumSet.of(AccessMask.GENERIC_READ),
                                EnumSet.of(FileAttributes.FILE_ATTRIBUTE_NORMAL),
                                EnumSet.of(SMB2ShareAccess.FILE_SHARE_READ),
                                SMB2CreateDisposition.FILE_OPEN,
                                EnumSet.of(SMB2CreateOptions.FILE_NON_DIRECTORY_FILE)
                            );
                String fileName = file.getFileName();
                byte[] fileContent = CommonUtil.readStream(file.getInputStream());
                fileName = fileName.substring(fileName.lastIndexOf("\\")+1);
                String fileSize = String.valueOf(file.getFileInformation().getStandardInformation().getEndOfFile());
                String fileTime = String.valueOf(file.getFileInformation().getBasicInformation().getLastWriteTime().toEpochMillis());

                String fileIdentifier = new DigestUtils("SHA-256").digestAsHex(fileContent);
                FileInfo result = new FileInfo();
                result.setFileContent(fileContent);
                result.setFileName(fileName);
                result.setFileIdentifier(fileIdentifier);
                return result;


            } catch (Exception e) {
                log.error("session connect share error: {}" + e.getMessage());
                throw new GenericException(e.getMessage());
            } finally {
                if (file != null)
                    file.getInputStream().close();
                connect.close();
            }
        } catch (Exception e) {
            log.error("Connection error: {}", e.getMessage());
            throw new GenericException(e.getMessage());
        }
    }

    public void mkDir (DiskShare share, String remoteUrl){
        String[] folderArray = remoteUrl.split("\\\\");
        String itemCodeFolder = folderArray[0]+"\\"+folderArray[1];
        String uuidFolder = itemCodeFolder + "\\" + folderArray[2];
        if(!share.folderExists(itemCodeFolder)){
            share.mkdir(itemCodeFolder);
        }
        share.mkdir(uuidFolder);
    }
    @Override
    public Health health() {
        try {
            connected();
            return Health.up().build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }

    public void connected() throws GenericException {
        try (Connection connect = smbClient.connect(url)) {
            AuthenticationContext context = new AuthenticationContext(user, password.toCharArray(), domain);
            Session session = connect.authenticate(context);

            try (DiskShare share = (DiskShare) session.connectShare(shareDir)) {
            } catch (Exception e) {
                log.error("session connect share error: {}" + e.getMessage());
                throw new GenericException(e.getMessage());
            }
        } catch (Exception e) {
            log.error("Connection error: {}", e.getMessage());
            throw new GenericException(e.getMessage());
        }

    }

    public void deleteFile(String filePath) throws GenericException {
        InputStream in = null;
        String remoteUrl = fileDir + "\\" + filePath;
        remoteUrl = remoteUrl.substring(0,remoteUrl.lastIndexOf("\\")+1);
        if (filePath.split(shareDir).length >1)
            remoteUrl =  filePath.split(shareDir)[1].substring(1);
        Connection connect ;
        try {
            connect = smbClient.connect(url);
            AuthenticationContext context = new AuthenticationContext(user, password.toCharArray(), domain);
            Session session = connect.authenticate(context);
            File file = null;
            try (DiskShare share = (DiskShare) session.connectShare(shareDir)) {

                if (Boolean.FALSE.equals(share.folderExists(remoteUrl))) {
                    throw new GenericException(ErrorMessage.FILE_NOT_FOUND + "[" + shareDir + "\\" + remoteUrl + "]");
                }

                share.rmdir(remoteUrl,true);

            }catch (Exception e){
                log.error("session connect share error: {}" + e.getMessage());
                throw new GenericException(e.getMessage());
            }finally {
                if (file != null)
                    file.getInputStream().close();
                connect.close();
            }
        }catch (Exception e){
            log.error("Connection error: {}", e.getMessage());
            throw new GenericException(e.getMessage());
        }
    }
}
