package ha.org.hk.memms.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class SearchResult implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Record> records;
    private int currentPage;
    private int totalPage;
    private Long totalCount;
    private String sortByField = "";
    // 0: asc, 1: desc
    private int sortByOrder = 0;
    private int pageSize = 200;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Record {
        private Integer id;
        private Integer itemCode;
        private String description;
        private String manufacturer;
        private String riskLevel;
        private String brand;
        private String model;
        private String medicalEquipment;
        private Integer activeEquipment;
        private long fileCount;
        private String createdBy;
        private Date createdDTM;
        private String modifiedBy;
        private Date modifiedDTM;
    }
}
