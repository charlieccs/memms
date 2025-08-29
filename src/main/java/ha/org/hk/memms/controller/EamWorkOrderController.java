package ha.org.hk.memms.controller;

import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.EamWorkOrder;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.WorkOrderFilter;
import ha.org.hk.memms.pojo.vo.request.ErpEamWorkOrderGet;
import ha.org.hk.memms.pojo.vo.request.ErpMemmsWoItem;
import ha.org.hk.memms.pojo.vo.request.WorkOrderNumberReq;
import ha.org.hk.memms.pojo.vo.response.WorkOrderFilterResponse;
import ha.org.hk.memms.service.EamWorkOrderService;
import ha.org.hk.memms.service.ErpWebservice;
import ha.org.hk.memms.service.MemmsWorkOrderFileService;
import ha.org.hk.memms.service.ServiceEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/eam_work_order")
public class EamWorkOrderController {

    @Autowired
    private EamWorkOrderService eamWorkOrderService;

    @Autowired
    private ErpWebservice erpWebservice;

    @Autowired
    private ServiceEventService serviceEventService;

    @Autowired
    private MemmsWorkOrderFileService memmsWorkOrderFileService;

    @PostMapping("/get") //Get data from Eam_Work_Order
    public Result<WorkOrderInfo> getWorkOrderInfo(@RequestBody WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        WorkOrderInfo workOrderInfo = null;
        workOrderInfo = eamWorkOrderService.getWorkOrderInfo(workOrderNumberReq);
        return Result.success(workOrderInfo);
    }

    @PostMapping("/getWithValidation") //Get data from Eam_Work_Order
    public Result<WorkOrderInfo> getWorkOrderInfoWithValidation(@RequestBody WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        WorkOrderInfo workOrderInfo = null;
        workOrderInfo = eamWorkOrderService.getWorkOrderInfoWithValidation(workOrderNumberReq);
        return Result.success(workOrderInfo);
    }

    @PostMapping("/filter") //Filter data from Eam_Work_Order
    public Result<WorkOrderFilterResponse> filterEamWorkOrder(@RequestBody WorkOrderFilter workOrderFilter) throws GenericException {
        WorkOrderFilterResponse eamWorkOrderList = new WorkOrderFilterResponse();
        eamWorkOrderList = eamWorkOrderService.getFilteredWorkOrders(workOrderFilter);
        eamWorkOrderList = memmsWorkOrderFileService.getWorkOrderNumbersWithRecords(eamWorkOrderList);
        if(eamWorkOrderList !=null){
            serviceEventService.insertSeviceEventStat(eamWorkOrderList.getWorkOrderInfoList());
        }
        return Result.success(eamWorkOrderList);
    }

    @PostMapping("/erp/load")
    public Result erpEamWorkOrderRefresh(@RequestBody ErpEamWorkOrderGet erpInput) throws GenericException {
        erpWebservice.updateEamWorkOrder(erpInput);
        return Result.success();
    }

    @PostMapping("/erp/get")
    public Result erpEamWorkOrderGet(@RequestBody ErpEamWorkOrderGet erpInput) throws GenericException {
        return Result.success(erpWebservice.erpEamWorkOrderGet(erpInput));
    }

    @PostMapping("/erp/batch/update")
    public Result erpEamWorkOrderBatchUpload(@RequestBody List<Integer> workOrderNumbers) throws GenericException{
        return Result.success(erpWebservice.batchUpdateErpEamWorkOrder(workOrderNumbers));
    }

    @PostMapping("/erp/update")
    public Result erpEamWorkOrderUpload() throws GenericException{
        erpWebservice.uploadErpWorkOrder();
        return Result.success();
    }

    @PostMapping("erp/upload/WOFile")
    public Result erpEamWorkOrderFileUpload() throws GenericException {
        log.info("Starting erpEamWorkOrderFileUpload method");
        erpWebservice.uploadErpWorkOrderFile();
        log.info("Successfully uploaded ERP work order file");
        return Result.success();
    }

}
