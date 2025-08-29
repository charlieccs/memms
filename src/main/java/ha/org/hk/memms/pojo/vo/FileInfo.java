package ha.org.hk.memms.pojo.vo;

import lombok.Data;

import java.io.File;

@Data
public class FileInfo {
    String fileName;
    String fileIdentifier;
    byte[] fileContent;
}
