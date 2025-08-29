package ha.org.hk.memms.service;

import ha.org.hk.memms.enumdata.EamWorkOrderStatus;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.AssetDetails;
import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.EamWorkOrder;
import ha.org.hk.memms.pojo.vo.WorkOrderFilter;
import ha.org.hk.memms.pojo.vo.request.WorkOrderNumberReq;
import ha.org.hk.memms.pojo.vo.response.WorkOrderFilterResponse;
import ha.org.hk.memms.repository.EamWorkOrderRepository;
import ha.org.hk.memms.repository.MaintStaffQualifyRepository;
import ha.org.hk.memms.repository.ServiceEventRepository;
import ha.org.hk.memms.utils.CommonUtil;
import ha.org.hk.memms.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class EamWorkOrderService {

    @Autowired
    EamWorkOrderRepository eamWorkOrderRepository;

    @Autowired
    MaintStaffQualifyRepository maintStaffQualifyRepository;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private ServiceEventRepository serviceEventRepository;

    @PersistenceContext
    EntityManager entityManager;

    public WorkOrderInfo getWorkOrderInfo(WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        WorkOrderInfo eamWorkOrder = eamWorkOrderRepository.findWorkOrderInfoByWorkOrderNumber(workOrderNumberReq.getWorkOrderNumber());
        return eamWorkOrder;
    }


    public WorkOrderInfo getWorkOrderInfoWithValidation(WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        if(!isStaffQualify(((HashMap<String, Integer>) ThreadLocalUtil.get()).get("staffId"), workOrderNumberReq.getWorkOrderNumber())) {
            log.error("Staff not qualified to view service events for work order number: {}", workOrderNumberReq.getWorkOrderNumber());
            throw new GenericException("Staff not qualified to view service events for work order number: " + workOrderNumberReq.getWorkOrderNumber());
        }
        return getWorkOrderInfo(workOrderNumberReq);
    }

    public boolean isStaffQualify(int staffId, int workOrderNumber) throws GenericException {

        EamWorkOrder eamWorkOrder = eamWorkOrderRepository.findByWorkOrderNumber(workOrderNumber);
        if (eamWorkOrder == null) {
            log.error("EamWorkOrder not found for work order number: {}", workOrderNumber);
            throw new GenericException("EamWorkOrder not found for work order number: " + workOrderNumber);
        }

        if(!((HashMap<String, String>) ThreadLocalUtil.get()).get("company").equals(eamWorkOrder.getMaintenanceBody())) {
            log.error("Staff not qualified to view service events for work order number: {}", workOrderNumber);
            throw new GenericException("Staff not qualified to view service events for work order number: " + workOrderNumber);
        }
        System.out.println(staffId);


        long count = maintStaffQualifyRepository.countQualifyingRecords(
                staffId,
               eamWorkOrder.getMaintenanceContractNumber(),
               eamWorkOrder.getItemCode(),
                eamWorkOrder.getManufacturer(),
                eamWorkOrder.getBrand(),
                eamWorkOrder.getModel()
        );

        return count > 0;
    }

    public WorkOrderFilterResponse getFilteredWorkOrders(WorkOrderFilter filter) throws GenericException {
        return CommonUtil.findByFilter(serviceEventRepository, entityManager, filter, true);
    }

    private Date parseDate(String dateStr) {
        if ("all".equals(dateStr)) return null;
        try {
            return new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH).parse(dateStr);
        } catch (ParseException e) {
            log.error("Error parsing receipt date: " + dateStr, e);
            return null;
        }
    }

    private WorkOrderInfo createEamWorkOrderInfo(EamWorkOrder eamWorkOrder) {
        if (eamWorkOrder == null) {
            return null;
        }

        WorkOrderInfo workOrderInfo = new WorkOrderInfo();
        workOrderInfo.setWorkOrderNumber(eamWorkOrder.getWorkOrderNumber());
        workOrderInfo.setWorkOrderType(eamWorkOrder.getWorkOrderType());
        workOrderInfo.setAssetNo(eamWorkOrder.getAssetNumber());
        workOrderInfo.setWorkOrderStatus(EamWorkOrderStatus.getPositionByName(eamWorkOrder.getWorkOrderStatus()));

        AssetDetails assetDetails = new AssetDetails();
        assetDetails.setSerialNo(eamWorkOrder.getSerialNumber());
        assetDetails.setAssetDescription(eamWorkOrder.getAssetDescription());
        assetDetails.setLocation(eamWorkOrder.getLocationCode());
        assetDetails.setHospital(eamWorkOrder.getHospitalCode());
        assetDetails.setModel(eamWorkOrder.getModel());
        assetDetails.setBrand(eamWorkOrder.getBrand());
        workOrderInfo.setAssetDetails(assetDetails);

        return workOrderInfo;
    }
}
