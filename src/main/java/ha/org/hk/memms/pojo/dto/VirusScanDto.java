package ha.org.hk.memms.pojo.dto;

import lombok.Data;

@Data
public class VirusScanDto {

    private String fileContent;
    private String fileName;
    private String fileExt;
}
