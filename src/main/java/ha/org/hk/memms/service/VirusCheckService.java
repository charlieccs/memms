package ha.org.hk.memms.service;

import com.alibaba.fastjson.JSONObject;
import ha.org.hk.memms.pojo.dto.VirusScanDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Objects;

@Service
@Slf4j
public class VirusCheckService {

    @Value("${restTemplate.virusScan.url}")
    private String virusScanUrl;
    @Value("${restTemplate.virusScan.runVirusScan}")
    private String runVirusScan;

    public Boolean virusScan(MultipartFile file) throws NoSuchAlgorithmException, IOException, KeyManagementException {
        System.out.println("Start Virus Scan");
        System.out.println("runVirusScan:" + runVirusScan);

        VirusScanDto virusScanDto = new VirusScanDto();
        if(!file.isEmpty()){
            String fileContentStr = "";
            fileContentStr = Base64.getEncoder().encodeToString(file.getBytes());
            virusScanDto.setFileContent(fileContentStr);
            virusScanDto.setFileName(file.getOriginalFilename());
            virusScanDto.setFileExt(Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf(".") + 1));
            System.out.println("fileContentStr:" + fileContentStr);
        }

        if (runVirusScan.equals("Y"))
        {
            System.out.println("Hello");
            System.out.println("virusScanUrl: "+ virusScanUrl);
            System.out.println("virusScanDto.getFileContent(): "+ virusScanDto.getFileContent());

            //
            SSLContext context = SSLContext.getInstance("TLSv1.2");
            context.init(null, null, null);
            CloseableHttpClient httpClient = HttpClientBuilder.create().setSslcontext(context).build();
            HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
            RestTemplate restTemplate = new RestTemplate(factory);
            //

            String resultStr = restTemplate.postForObject(virusScanUrl, virusScanDto, String.class);
            System.out.println("resultStr: "+ resultStr);
            JSONObject jsonObject=JSONObject.parseObject(resultStr);
            return Objects.equals(jsonObject.get("isVirus").toString(), "true");
        }
        return false;
    }
}
