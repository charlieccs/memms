package ha.org.hk.memms.pojo.vo.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class FileData {
    private Integer id;
    private String fileName;

    public FileData(Integer id, String fileName) {
        this.id = id;
        this.fileName = fileName;
    }
}