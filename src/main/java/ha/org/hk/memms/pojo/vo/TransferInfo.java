package ha.org.hk.memms.pojo.vo;

import lombok.Data;
import lombok.NonNull;

import java.io.Serializable;
import java.util.Date;

@Data
public class TransferInfo implements Serializable {
    @NonNull
    private String brand;
    @NonNull
    private String model;
    @NonNull
    private String manufacturer;
    @NonNull
    private String type;
    @NonNull
    private String oldFilePath;
    private int mbmId;
    private String version = null;
    private Date publishDate = null;
}
