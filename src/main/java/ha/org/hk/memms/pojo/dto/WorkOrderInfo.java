package ha.org.hk.memms.pojo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ha.org.hk.memms.enumdata.*;
import ha.org.hk.memms.pojo.entity.EamWorkOrder;
import ha.org.hk.memms.pojo.entity.MemmsEquipment;
import ha.org.hk.memms.pojo.entity.MemmsWorkOrder;
import ha.org.hk.memms.pojo.entity.ServiceEvent;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.util.ObjectUtils;

import java.util.Date;

import static ha.org.hk.memms.enumdata.SeType.On_Site;
import static ha.org.hk.memms.enumdata.SeType.Remote;

@Data
public class WorkOrderInfo {
    private int workOrderNumber;
    private String workOrderType;
    private String workOrderStatus;
    private String eamWOStatus;
    private String maintenanceBody;

    // Latest service event related info
    private int isCheckedIn;
    private int serviceEventCount;
    private int infoSeCount;
    private String followUpActions;
    private String nextFollowUpDetails;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date nextServiceExpectedCompleteDtm;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    @JsonProperty("seLastSavedDateTime")
    private Date seLastSavedDateTime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date lastCheckOutDateTime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date pmScheduledDateTime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date cmBreakdownDateTime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date workOrderCreationDateTime;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Date workOrderScheduledDateTime;
    private String equipmentCollectedBy;
    private String remarkForVendor;
    private String remarkForAdmin;
    private Integer assetNo;
    private String workOrderDescription;
    private String haContactPerson;
    private String haContactEmail;
    private String haContactPhone;
    private String lastAttendedBy;
    private String lastAttendedByStaffNum;
    @JsonIgnore
    private String haContactPersonAndPhone;
    private String maintenanceContractNumber;
    private Integer workRequestNumber;
    private Boolean hasFile;
    private AssetDetails assetDetails;

    // Eam work order field; Check if created work order
    private int woInMemms;


    @JsonIgnore
    private String cluster;

    public WorkOrderInfo() {}
    public WorkOrderInfo(Object memmsWorkOrder, MemmsEquipment memmsEquipment, boolean isEam){
            WorkOrderInfo workOrderInfo = new WorkOrderInfo();
        if (memmsWorkOrder != null) {
            BeanUtils.copyProperties(memmsWorkOrder, workOrderInfo);
        }
            this.workOrderNumber = workOrderInfo.getWorkOrderNumber();
            this.workOrderType = workOrderInfo.getWorkOrderType();
            if(isEam)
                this.workOrderStatus = EamWorkOrderStatus.getPositionByName(workOrderInfo.getWorkOrderStatus());
            else
                this.workOrderStatus = WorkOrderStatus.getPositionByName(workOrderInfo.getWorkOrderStatus());
            this.maintenanceBody = workOrderInfo.getMaintenanceBody();
            this.pmScheduledDateTime = workOrderInfo.getPmScheduledDateTime();
            this.cmBreakdownDateTime = workOrderInfo.getCmBreakdownDateTime();
            this.workOrderCreationDateTime = workOrderInfo.getWorkOrderCreationDateTime();
            this.lastAttendedBy = workOrderInfo.getLastAttendedBy();
            this.lastAttendedByStaffNum = workOrderInfo.getLastAttendedByStaffNum();

        if ("Corrective".equals(this.workOrderType)) {
            this.workOrderScheduledDateTime = new Date(Math.max(
                    workOrderInfo.getWorkOrderCreationDateTime() != null ? workOrderInfo.getWorkOrderCreationDateTime().getTime() : 0,
                    workOrderInfo.getCmBreakdownDateTime() != null ? workOrderInfo.getCmBreakdownDateTime().getTime() : 0
            ));
        } else if ("Preventive".equals(this.workOrderType)) {
            this.workOrderScheduledDateTime = new Date(Math.max(
                    workOrderInfo.getWorkOrderCreationDateTime() != null ? workOrderInfo.getWorkOrderCreationDateTime().getTime() : 0,
                    workOrderInfo.getPmScheduledDateTime() != null ? workOrderInfo.getPmScheduledDateTime().getTime() : 0
            ));
        }

            this.workOrderDescription = workOrderInfo.getWorkOrderDescription();
            this.workRequestNumber = workOrderInfo.getWorkRequestNumber();
            this.maintenanceContractNumber = workOrderInfo.getMaintenanceContractNumber();

            if(workOrderInfo.getHaContactPersonAndPhone()!=null) {
                String[] haContactPersonAndPhone = workOrderInfo.getHaContactPersonAndPhone().split("\\(");
                if (haContactPersonAndPhone.length > 0) {
                    this.haContactPerson = haContactPersonAndPhone[0].trim();
                }
                if (haContactPersonAndPhone.length > 1) {
                    this.haContactPhone = haContactPersonAndPhone[1].replace(")", "");
                }
            }

            this.equipmentCollectedBy = memmsEquipment.getEquipmentCollectedBy();
            this.haContactEmail = workOrderInfo.getHaContactEmail();
            this.assetNo = memmsEquipment.getAssetNumber();
            this.remarkForVendor = workOrderInfo.getRemarkForVendor();
            this.remarkForAdmin = workOrderInfo.getRemarkForAdmin();
            this.assetDetails = new AssetDetails();
            this.assetDetails.setSerialNo(memmsEquipment.getSerialNumber());
            this.assetDetails.setModel(memmsEquipment.getModel());
            this.assetDetails.setBrand(memmsEquipment.getBrand());
            this.assetDetails.setManufacturer(memmsEquipment.getManufacturer());
            this.assetDetails.setAssetDescription(memmsEquipment.getAssetDescription());
            this.assetDetails.setAssetDepartment(memmsEquipment.getAssetOwner());
            this.assetDetails.setAssetContractor(memmsEquipment.getMaintBody());
            this.assetDetails.setAssetOwner(memmsEquipment.getAssetOwner());
            this.assetDetails.setHospital(memmsEquipment.getHospitalCode());
            this.assetDetails.setLocation(memmsEquipment.getLocationCode());
            this.assetDetails.setEquipmentStatus(memmsEquipment.getEquipmentStatus());
            this.assetDetails.setClusterCode(memmsEquipment.getClusterCode());
            this.assetDetails.setDOB(memmsEquipment.getDOB());
            this.assetDetails.setMaintContractNumber(memmsEquipment.getMaintContractNumber());
            this.assetDetails.setMaintBody(memmsEquipment.getMaintBody());
            this.assetDetails.setMaintJointDate(memmsEquipment.getMaintJointDate());
            this.assetDetails.setMaintExpiryDate(memmsEquipment.getMaintExpiryDate());
            this.assetDetails.setResponseTime(memmsEquipment.getResponseTime());
            this.assetDetails.setMaxRepairTime(memmsEquipment.getMaxRepairTime());
            this.assetDetails.setLastPmDate(memmsEquipment.getLastPmDate());
            this.assetDetails.setMaintContractPerson(memmsEquipment.getMaintContractPerson());
            this.assetDetails.setMaintContractEmail(memmsEquipment.getMaintContractEmail());
            this.assetDetails.setMaintContractPhone(memmsEquipment.getMaintContractPhone());
    }

    public WorkOrderInfo(Object memmsWorkOrder,  MemmsEquipment memmsEquipment, ServiceEvent serviceEvent, boolean isEam){
        this(memmsWorkOrder, memmsEquipment, isEam);
//        this.woInMemms = 0;
        //Latest Service Event
        if (serviceEvent != null ){
            this.seLastSavedDateTime = serviceEvent.getLastSavedDtm();
            this.lastCheckOutDateTime = serviceEvent.getSeCheckOutDatetime();

            // Maps SeStatus display value to corresponding integer code
            switch (serviceEvent.getSeStatus()) {
                case "Checked In":
                    if(Remote.getDisplayValue().equalsIgnoreCase(serviceEvent.getSeType()))
                        this.isCheckedIn = 8;
                    else
                        this.isCheckedIn = 1;
                    break;
                case "Await Collect":
                    this.isCheckedIn = 2;
                    break;
                case "Collected":
                    this.isCheckedIn = 3;
                    break;
                case "In Progress":
                    this.isCheckedIn = 4;
                    break;
                case "Await Return":
                    this.isCheckedIn = 5;
                    break;
                case "Pending Checkout":
                    this.isCheckedIn = 7;
                    break;
                default:
                    this.isCheckedIn = 0;
            }

            this.followUpActions = FollowUpActions.getPositionByName(serviceEvent.getFollowUpActions());
            this.nextFollowUpDetails = NextFollowUpDetails.getPositionByName(serviceEvent.getNextFollowUpDetails());
            this.nextServiceExpectedCompleteDtm = serviceEvent.getNextServiceExpectedCompleteDtm();
//            this.woInMemms = 1;
        }
    }

    public WorkOrderInfo(Object memmsWorkOrder, MemmsEquipment memmsEquipment, ServiceEvent serviceEvent, EamWorkOrder eamWorkOrder, boolean isEam){
        this(memmsWorkOrder, memmsEquipment, serviceEvent, isEam);
        this.eamWOStatus = EamWorkOrderStatus.getPositionByName(eamWorkOrder.getWorkOrderStatus());
    }

    public WorkOrderInfo(Object eamWorkOrder, MemmsEquipment memmsEquipment, ServiceEvent serviceEvent, MemmsWorkOrder memmsWorkOrder, boolean isEam){
        this(eamWorkOrder, memmsEquipment, serviceEvent, isEam);
        if (memmsWorkOrder != null){
            this.woInMemms = 1;
        }else{
            this.woInMemms = 0;
        }
    }

}
