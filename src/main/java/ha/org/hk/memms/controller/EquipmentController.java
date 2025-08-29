package ha.org.hk.memms.controller;

import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.EquipmentStatus;
import ha.org.hk.memms.pojo.entity.EquipmentStatusLog;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.request.AssetNumberRequest;
import ha.org.hk.memms.pojo.vo.request.CollectReturnRequest;
import ha.org.hk.memms.pojo.vo.request.FilePathRequest;
import ha.org.hk.memms.pojo.vo.request.WardSummaryRequest;
import ha.org.hk.memms.pojo.vo.response.EquipmentListResponse;
import ha.org.hk.memms.pojo.vo.response.WardSummaryResponse;
import ha.org.hk.memms.pojo.vo.response.WorkshopWOList;
import ha.org.hk.memms.repository.EquipmentStatusLogRepository;
import ha.org.hk.memms.service.AssetInfoService;
import ha.org.hk.memms.service.WorkOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.util.List;

@RequestMapping("/equipment")
@RestController
@Slf4j
public class EquipmentController {
    @Autowired
    AssetInfoService assetInfoService;
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private EquipmentStatusLogRepository equipmentStatusLogRepository;

    @PostMapping("/info")
    public Result<EquipmentStatus> getEquipmentInfo(@RequestBody AssetNumberRequest assetNumberRequest) throws GenericException {
        return Result.success(assetInfoService.getEquipmentInfo(assetNumberRequest));
    }

    @PostMapping("/equipmentLogInfo")
    public Result<List<EquipmentStatusLog>> equipmentLogInfo(@RequestParam Integer workOrderNumber) throws GenericException {
        return Result.success(equipmentStatusLogRepository.findAllByWorkOrderNumberOrderByIdDesc(workOrderNumber));
    }

    @PostMapping("/wardSummary")
    public Result<WardSummaryResponse> getWardSummary(@RequestBody WardSummaryRequest wardSummaryRequest) {
        WardSummaryResponse wardSummaryResponse = null;
        wardSummaryResponse = assetInfoService.getWardSummary(wardSummaryRequest);
        return Result.success(wardSummaryResponse);
    }

    @PostMapping("/list")
    public Result<EquipmentListResponse> getEquipmentList(
            @RequestParam(name="pageNo", defaultValue = "1") int pageNo
            ,@RequestParam(name="pageSize", defaultValue = "10") int pageSize){
        return Result.success(assetInfoService.getEquipmentPage(pageNo, pageSize));
    }

    @PostMapping("/processExcel")
    public Result<String> processExcelFile(@RequestBody FilePathRequest filePathRequest) {
        try {
            String filePath = URLDecoder.decode(filePathRequest.getFilePath(), "UTF-8");
            assetInfoService.processExcelFile(filePath);
            return Result.success("Excel file processed successfully.");
        } catch (Exception e) {
            log.error("Error processing Excel file", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * Handles the collection or return of workshop work orders.
     *
     * This method processes the request to retrieve information about workshop work orders
     * for collection or return. It delegates the operation to the service layer, which
     * performs the necessary business logic to fetch the relevant data.
     *
     * @param collectReturnRequest The request object containing the details required
     *                             to identify the workshop work orders for collection or return.
     * @return A Result object containing a list of workshop work orders wrapped in a
     *         `WorkshopWOList` object.
     * @throws GenericException If an error occurs during the processing of the request.
     */
    @PostMapping("/collectReturn")
    public Result<WorkshopWOList> workshopWOCollectReturn(@RequestBody CollectReturnRequest collectReturnRequest) throws GenericException {
        // Initialize a new WorkshopWOList object to hold the response data
        WorkshopWOList workshopWOList = new WorkshopWOList();

        // Delegate the request to the service layer to fetch the workshop work order information
        workshopWOList = workOrderService.getWorkshopWorkOrderInfo(collectReturnRequest);

        // Return the fetched data wrapped in a success response
        return Result.success(workshopWOList);
    }

    /**
     * Retrieves a list of workshop work orders for collection or return.
     *
     * This method processes the request to fetch detailed information about workshop work orders
     * based on the provided criteria. It delegates the operation to the service layer, which
     * handles the business logic for retrieving the relevant data.
     *
     * @param collectReturnRequest The request object containing the details required
     *                             to identify the workshop work orders for collection or return.
     * @return A Result object containing a `WorkshopWOList` with the list of workshop work orders.
     * @throws GenericException If an error occurs during the processing of the request.
     */
    @PostMapping("/collectReturn/list")
    public Result<WorkshopWOList> workshopWOCollectReturnList(@RequestBody CollectReturnRequest collectReturnRequest) throws GenericException {
        try {
            // Initialize a new WorkshopWOList object to hold the response data
            WorkshopWOList workshopWOList = new WorkshopWOList();

            // Delegate the request to the service layer to fetch the workshop work order information
            workshopWOList = workOrderService.getWorkshopWorkOrderInfoList(collectReturnRequest);

            // Return the fetched data wrapped in a success response
            return Result.success(workshopWOList);
        }catch (GenericException e){
            log.error("Error processing Collect Return", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * Confirms the collection or return of workshop work orders.
     *
     * This method processes the request to confirm the collection or return of workshop work orders.
     * It delegates the operation to the service layer, which handles the business logic for updating
     * the status of the work orders and related service events.
     *
     * @param collectReturnRequest The request object containing the details required
     *                             to confirm the collection or return of workshop work orders.
     * @return A Result object containing a `WorkshopWOList` with the updated workshop work orders.
     * @throws GenericException If an error occurs during the processing of the request.
     */
    @PostMapping("/collectReturn/confirm")
    public Result<WorkshopWOList> confirmWorkshopWorkOrder(@RequestBody CollectReturnRequest collectReturnRequest) throws GenericException {
        WorkshopWOList workshopWOList = new WorkshopWOList();
        workshopWOList = workOrderService.confirmWorkshopWorkOrder(collectReturnRequest);
        return Result.success(workshopWOList);
    }

}
