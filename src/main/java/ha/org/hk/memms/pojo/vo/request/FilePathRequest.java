package ha.org.hk.memms.pojo.vo.request;


import lombok.Data;

@Data
public class FilePathRequest {
    private String filePath;

    // Getter and Setter
    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

}


