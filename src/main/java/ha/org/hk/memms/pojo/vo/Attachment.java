package ha.org.hk.memms.pojo.vo;

import lombok.Data;

@Data
public class Attachment {
    private String fileName;
    private byte[] fileContent;
    private Long fileSize;

    public Attachment(String fileName, byte[] fileContent) {
        super();
        this.fileName = fileName;
        this.fileContent = fileContent;
        this.fileSize = (long) fileContent.length;

    }
}
