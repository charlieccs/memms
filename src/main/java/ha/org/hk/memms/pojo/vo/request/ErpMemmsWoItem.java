package ha.org.hk.memms.pojo.vo.request;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.DateSerializer;
import ha.org.hk.memms.enumdata.WorkOrderStatus;
import ha.org.hk.memms.pojo.entity.MaintVendor;
import ha.org.hk.memms.pojo.entity.MemmsWorkOrder;
import lombok.Data;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;

import static ha.org.hk.memms.enumdata.WorkOrderStatus.Reviewed;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErpMemmsWoItem implements Serializable{
        @JsonAlias({"VENDOR_GLN"})
        private String VENDOR_GLN;

        @JsonAlias({"HA_GLN"})
        private String HA_GLN;

        @JsonAlias({"MESSAGE_TYPE"})
        private String MESSAGE_TYPE;

        @JsonAlias({"MESSAGE_SUBTYPE"})
        private String MESSAGE_SUBTYPE;

        @JsonAlias({"HA_ASSET_NO"})
        @JsonProperty("assetNumber")
        private String HA_ASSET_NO;

        @JsonAlias({"HA_WORK_ORDER_NO"})
        @JsonProperty("workOrderNumber")
        private String HA_WORK_ORDER_NO;

        @JsonAlias({"VENDOR_REF_NO"})
        private String VENDOR_REF_NO;

        @JsonAlias({"HA_WORK_ORDER_TYPE"})
        @JsonProperty("workOrderType")
        private String HA_WORK_ORDER_TYPE;

        @JsonAlias({"WORK_ORDER_STATUS"})
        @JsonProperty("workOrderStatus")
        private String WORK_ORDER_STATUS;

        @JsonAlias({"VENDOR_CALL_RECEIVED_DT"})
        @JsonProperty("callReceivedDateTime")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyyMMddHHmmssSSS")
        private String VENDOR_CALL_RECEIVED_DT;

        @JsonAlias({"EQUIP_RECEIVED_DT"})
        @JsonProperty("equipReceivedDateTime")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyyMMddHHmmssSSS")
        private String EQUIP_RECEIVED_DT;

        @JsonAlias({"ATTENDANCE_DT"})
        @JsonProperty("attendanceDateTime")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyyMMddHHmmssSSS")
        private String ATTENDANCE_DT;

        @JsonAlias({"HOSP_CODE"})
        @JsonProperty("hospitalCode")
        private String HOSP_CODE;

        @JsonAlias({"CAUSE"})
        @JsonProperty("failureCauseCode")
        private String CAUSE;

        @JsonAlias({"RESOLUTION"})
        @JsonProperty("repairResolutionCode")
        private String RESOLUTION;

        @JsonAlias({"CM_REINSTMT_DT"})
        @JsonProperty("cmReinstatementDateTime")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyyMMddHHmmssSSS")
        private String CM_REINSTMT_DT;

        @JsonAlias({"PM_COMPLETION_DT"})
        @JsonProperty("pmCompletionDateTime")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyyMMddHHmmssSSS")
        private String PM_COMPLETION_DT;

        @JsonAlias({"LABOR_COST"})
        @JsonProperty("labourCost")
        private String LABOR_COST;

        @JsonAlias({"MATERIAL_DESC"})
        private String MATERIAL_DESC;

        @JsonAlias({"MATERIAL_COST"})
        private String MATERIAL_COST;

        @JsonAlias({"DISINFECTION_STATUS"})
        @JsonProperty("disinfectionStatus")
        private String DISINFECTION_STATUS;

        @JsonAlias({"TECHNICIAN_NAME"})
        @JsonProperty("technicianName")
        private String TECHNICIAN_NAME;

        @JsonAlias({"CM_BKDN_DT"})
        @JsonProperty("cmBreakdownDateTime")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyyMMddHHmmssSSS")
        private String CM_BKDN_DT;

        @JsonAlias({"PM_SCHEDULE_DT"})
        @JsonProperty("pmScheduledDateTime")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyyMMddHHmmssSSS")
        private String PM_SCHEDULE_DT;

        @JsonAlias({"FAILURE"})
        @JsonProperty("failureSymptomCode")
        private String FAILURE;

        @JsonAlias({"EQUIP_CONDITION"})
        @JsonProperty("equipmentCondition")
        private String EQUIP_CONDITION;

        @JsonAlias({"ADDL_LABOR_COST"})
        @JsonProperty("additionalLabourCost")
        private String ADDL_LABOR_COST;

        @JsonAlias({"ADDL_MATERIAL_COST"})
        @JsonProperty("additionalMaterialCost")
        private String ADDL_MATERIAL_COST;

        @JsonAlias({"ADDL_MATERIAL_DESC"})
        @JsonProperty("additionalMaterialDescription")
        private String ADDL_MATERIAL_DESC;

        @JsonAlias({"WO_COMPLETED_BY"})
        @JsonProperty("workOrderCompletedBy")
        private String WO_COMPLETED_BY;

        @JsonAlias({"RESULT_AND_ACTION_TAKEN"})
        @JsonProperty("resultAndActionTaken")
        private String RESULT_AND_ACTION_TAKEN;

        @JsonAlias({"SERVICE_RPT_REF"})
        @JsonProperty("serviceReportReference")
        private String SERVICE_RPT_REF;

        @JsonAlias({"MESSAGE_TIMESTAMP"})
        @JsonFormat(pattern = "yyyyMMddHHmmssSSS")
        private String MESSAGE_TIMESTAMP;

        @JsonAlias({"WO_VERSION_NUMBER"})
        private String WO_VERSION_NUMBER;

        @JsonAlias({"PM_NON_COMPLIANCE_REASON"})
        @JsonProperty("pmNonComplianceReason")
        private String PM_NON_COMPLIANCE_REASON;

        public void setMESSAGE_TIMESTAMP(Date MESSAGE_TIMESTAMP) {
                if( MESSAGE_TIMESTAMP != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.MESSAGE_TIMESTAMP = dateFormat.format(MESSAGE_TIMESTAMP);
                }
                else{
                        this.MESSAGE_TIMESTAMP = "";
                }
        }

        public void setVENDOR_CALL_RECEIVED_DT(Date VENDOR_CALL_RECEIVED_DT){
                if( VENDOR_CALL_RECEIVED_DT != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.VENDOR_CALL_RECEIVED_DT = dateFormat.format(VENDOR_CALL_RECEIVED_DT);
                }
                else{
                        this.VENDOR_CALL_RECEIVED_DT = "";
                }
        }
        public void setEQUIP_RECEIVED_DT(Date EQUIP_RECEIVED_DT){
                if( EQUIP_RECEIVED_DT != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.EQUIP_RECEIVED_DT = dateFormat.format(EQUIP_RECEIVED_DT);
                }else{
                        this.EQUIP_RECEIVED_DT = "";
                }
        }

        public void setATTENDANCE_DT(Date ATTENDANCE_DT) {
                if( ATTENDANCE_DT != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.ATTENDANCE_DT = dateFormat.format(ATTENDANCE_DT);
                }else{
                        this.ATTENDANCE_DT = "";
                }
        }

        public void setCM_REINSTMT_DT(Date CM_REINSTMT_DT) {
                if( CM_REINSTMT_DT != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.CM_REINSTMT_DT = dateFormat.format(CM_REINSTMT_DT);
                }else{
                        this.CM_REINSTMT_DT = "";
                }
        }

        public void setPM_COMPLETION_DT(Date PM_COMPLETION_DT) {
                if( PM_COMPLETION_DT != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.PM_COMPLETION_DT = dateFormat.format(PM_COMPLETION_DT);
                }
                else{
                        this.PM_COMPLETION_DT = "";
                }
        }



        public void setCM_BKDN_DT(Date CM_BKDN_DT) {
                if( CM_BKDN_DT != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.CM_BKDN_DT = dateFormat.format(CM_BKDN_DT);
                }else{
                        this.CM_BKDN_DT = "";
                }
        }

        public void setPM_SCHEDULE_DT(Date PM_SCHEDULE_DT) {
                if( PM_SCHEDULE_DT != null ) {
                        DateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                        this.PM_SCHEDULE_DT = dateFormat.format(PM_SCHEDULE_DT);
                }else{
                        this.PM_SCHEDULE_DT = "";
                }
        }
        public ErpMemmsWoItem(){};
        public ErpMemmsWoItem(MemmsWorkOrder m, MaintVendor v){
                // From vendor table
                this.setHA_GLN(Objects.toString(v.getHaGln(), ""));
                this.setVENDOR_GLN(Objects.toString(v.getVendorGln(),""));
                this.setMESSAGE_TYPE("WORDRSP");
                this.setMESSAGE_SUBTYPE("Work Order Reply");
                //From Memms work order table
                this.setPM_NON_COMPLIANCE_REASON(Objects.toString(m.getPmNonComplianceReason(),""));
                this.setSERVICE_RPT_REF(Objects.toString(m.getServiceReportReference(),""));
                this.setRESULT_AND_ACTION_TAKEN(Objects.toString(m.getResultAndActionTaken(),""));
                this.setWO_COMPLETED_BY(Objects.toString(m.getWorkOrderCompletedBy(),""));
                this.setADDL_MATERIAL_DESC(Objects.toString(m.getAdditionalMaterialDescription(),""));
                this.setEQUIP_CONDITION(Objects.toString(m.getEquipmentCondition(),""));
                this.setFAILURE(Objects.toString(m.getFailureSymptomCode(),""));
                this.setTECHNICIAN_NAME(Objects.toString(m.getTechnicianName(),""));
                this.setDISINFECTION_STATUS(Objects.toString(m.getDisinfectionStatus(),""));
                this.setRESOLUTION(Objects.toString(m.getRepairResolutionCode(),""));
                this.setCAUSE(Objects.toString(m.getFailureCauseCode(),""));
                this.setHOSP_CODE(Objects.toString(m.getHospitalCode(),""));
                this.setWORK_ORDER_STATUS("Complete");
                this.setVENDOR_REF_NO(Objects.toString(m.getVendorReferenceNumber(), ""));
                if (ObjectUtils.isEmpty(m.getWorkOrderVersion()))
                        this.setWO_VERSION_NUMBER("1");
                else
                        this.setWO_VERSION_NUMBER(Objects.toString(m.getWorkOrderVersion()+1, ""));
                this.setMATERIAL_COST("");
                this.setMATERIAL_DESC("");
                this.setMESSAGE_SUBTYPE("Work Order Reply");
                this.setMESSAGE_TYPE("WORDRSP");
                this.setADDL_MATERIAL_COST(Objects.toString(Objects.toString(m.getAdditionalMaterialCost(), ""),""));
                this.setADDL_LABOR_COST(Objects.toString(Objects.toString(m.getAdditionalLabourCost(), ""),""));
                this.setLABOR_COST(Objects.toString(Objects.toString(m.getLabourCost(), ""),""));
                this.setHA_WORK_ORDER_TYPE(Objects.toString(m.getWorkOrderType(),""));
                this.setHA_WORK_ORDER_NO(Objects.toString(Objects.toString(m.getWorkOrderNumber(), ""),""));
                this.setHA_ASSET_NO(Objects.toString(Objects.toString(m.getAssetNumber(), ""),""));
                this.setMESSAGE_TIMESTAMP(new Date());
                this.setATTENDANCE_DT(m.getAttendanceDateTime());
                this.setEQUIP_RECEIVED_DT(m.getEquipReceivedDateTime());
                this.setPM_SCHEDULE_DT(m.getPmScheduledDateTime());
                this.setPM_COMPLETION_DT(m.getPmCompletionDateTime());
                this.setCM_BKDN_DT(m.getCmBreakdownDateTime());
                this.setCM_REINSTMT_DT(m.getCmReinstatementDateTime());
                this.setVENDOR_CALL_RECEIVED_DT(m.getCallReceivedDateTime());
        }

        @Override
        public String toString() {
                return "{" +
                        " \"VENDOR_GLN\"='" + VENDOR_GLN + '\'' +
                        ", \"HA_GLN\"='" + HA_GLN + '\'' +
                        ", \"VENDOR_REF_NO\"='" + VENDOR_REF_NO + '\'' +
                        ", \"MESSAGE_TYPE\"='" + MESSAGE_TYPE + '\'' +
                        ", \"MESSAGE_SUBTYPE\"='" + MESSAGE_SUBTYPE + '\'' +
                        ", \"MATERIAL_COST\"='" + MATERIAL_COST + '\'' +
                        ", \"MATERIAL_DESC\"='" + MATERIAL_DESC + '\'' +
                        ", \"MESSAGE_TIMESTAMP\"='" + MESSAGE_TIMESTAMP + '\'' +
                        ", \"WO_VERSION_NUMBER\"='" + WO_VERSION_NUMBER + '\'' +
                        ", \"HA_ASSET_NO\"='" + HA_ASSET_NO + '\'' +
                        ", \"HA_WORK_ORDER_NO\"='" + HA_WORK_ORDER_NO + '\'' +
                        ", \"HA_WORK_ORDER_TYPE\"='" + HA_WORK_ORDER_TYPE + '\'' +
                        ", \"WORK_ORDER_STATUS\"='" + WORK_ORDER_STATUS + '\'' +
                        ", \"VENDOR_CALL_RECEIVED_DT\"='" + VENDOR_CALL_RECEIVED_DT + '\'' +
                        ", \"EQUIP_RECEIVED_DT\"='" + EQUIP_RECEIVED_DT + '\'' +
                        ", \"ATTENDANCE_DT\"='" + ATTENDANCE_DT + '\'' +
                        ", \"HOSP_CODE\"='" + HOSP_CODE + '\'' +
                        ", \"CAUSE\"='" + CAUSE + '\'' +
                        ", \"RESOLUTION\"='" + RESOLUTION + '\'' +
                        ", \"CM_REINSTMT_DT\"='" + CM_REINSTMT_DT + '\'' +
                        ", \"PM_COMPLETION_DT\"='" + PM_COMPLETION_DT + '\'' +
                        ", \"LABOR_COST\"='" + LABOR_COST + '\'' +
                        ", \"DISINFECTION_STATUS\"='" + DISINFECTION_STATUS + '\'' +
                        ", \"TECHNICIAN_NAME\"='" + TECHNICIAN_NAME + '\'' +
                        ", \"CM_BKDN_DT\"='" + CM_BKDN_DT + '\'' +
                        ", \"PM_SCHEDULE_DT\"='" + PM_SCHEDULE_DT + '\'' +
                        ", \"FAILURE\"='" + FAILURE + '\'' +
                        ", \"EQUIP_CONDITION\"='" + EQUIP_CONDITION + '\'' +
                        ", \"ADDL_LABOR_COST\"='" + ADDL_LABOR_COST + '\'' +
                        ", \"ADDL_MATERIAL_COST\"='" + ADDL_MATERIAL_COST + '\'' +
                        ", \"ADDL_MATERIAL_DESC\"='" + ADDL_MATERIAL_DESC + '\'' +
                        ", \"WO_COMPLETED_BY\"='" + WO_COMPLETED_BY + '\'' +
                        ", \"RESULT_AND_ACTION_TAKEN\"='" + RESULT_AND_ACTION_TAKEN + '\'' +
                        ", \"SERVICE_RPT_REF\"='" + SERVICE_RPT_REF + '\'' +
                        ", \"PM_NON_COMPLIANCE_REASON\"='" + PM_NON_COMPLIANCE_REASON + '\'' +
                        '}';
        }
}
