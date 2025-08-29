package ha.org.hk.memms.pojo.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@ToString
public class WorkshopWOList {

    private String type;
    private int mbmId;
    private int manualLibraryRecords;
    private AssetDetails assetDetails;
    private List<Maintenance> maintenanceList;

    // Getters and Setters

    @Data
    @NoArgsConstructor
    @ToString
    public static class AssetDetails {
        private String equipmentStatus;
        private String serialNo;
        private String hospital;
        private String location;
        private String manufacturer;
        private int assetNumber;
        private String assetDescription;
        private String assetOwner;
        private String assetDepartment;
        private String assetContractor;
        private String model;
        private String brand;
        private String clusterCode;
        private String maintContractNumber;
        private String maintBody;
        @JsonFormat(shape = JsonFormat.Shape.NUMBER)
        private Date maintJointDate;
        @JsonFormat(shape = JsonFormat.Shape.NUMBER)
        private Date maintExpiryDate;
        private String responseTime;
        private String maxRepairTime;
        @JsonFormat(shape = JsonFormat.Shape.NUMBER)
        private Date lastPmDate;
        @JsonFormat(shape = JsonFormat.Shape.NUMBER)
        //private Date nextPmDate;
        private String maintContractPerson;
        private String maintContractEmail;
        private String maintContractPhone;
        private String collectedBy;
        @JsonFormat(shape = JsonFormat.Shape.NUMBER)
        private Date dob;
    }

    @Data
    @NoArgsConstructor
    @ToString
    public static class Maintenance {
        private String maintenanceBody;
        private List<WorkOrderInfo> workOrderInfoList;

        public Maintenance(String key, ArrayList<Object> objects) {
            this.maintenanceBody = key;
            this.workOrderInfoList = new ArrayList<>();
        }
    }

    @Data
    @NoArgsConstructor
    @ToString
    public static class WorkOrderInfo {
        private int workOrderNumber;
        private int seNum;
        private String workOrderType;
        private String workOrderStatus;
        private String workOrderDescription;
        private String maintenanceContractor;
        @JsonFormat(shape = JsonFormat.Shape.NUMBER)
        private Date scheduledCollectedDate;
        private ServiceEventRecord serviceEventRecord;

        public WorkOrderInfo(Integer workOrderNumber, Integer seNum, String workOrderType, String workOrderStatus,
                             String workOrderDescription, String maintenanceContractor, Date scheduledCollectedDate,
                             ServiceEventRecord serviceEventRecord) {
            this.workOrderNumber = workOrderNumber;
            this.seNum = seNum;
            this.workOrderType = workOrderType;
            this.workOrderStatus = workOrderStatus;
            this.workOrderDescription = workOrderDescription;
            this.maintenanceContractor = maintenanceContractor;
            this.scheduledCollectedDate = scheduledCollectedDate;
            this.serviceEventRecord = serviceEventRecord;
        }
    }
}