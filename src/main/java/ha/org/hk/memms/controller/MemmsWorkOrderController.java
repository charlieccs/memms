package ha.org.hk.memms.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import ha.org.hk.memms.annotation.RoleCheck;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.dto.WOFileInfo;
import ha.org.hk.memms.pojo.dto.WorkOrderInfo;
import ha.org.hk.memms.pojo.entity.MemmsWorkOrderApprovalLog;
import ha.org.hk.memms.pojo.vo.Attachment;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.WorkOrderFilter;
import ha.org.hk.memms.pojo.vo.request.*;
import ha.org.hk.memms.pojo.vo.response.AccessBadge;
import ha.org.hk.memms.pojo.vo.response.MultipleCheckoutInformationResponse;
import ha.org.hk.memms.pojo.vo.response.WorkOrderCompletionStatusResponse;
import ha.org.hk.memms.pojo.vo.response.WorkOrderFilterResponse;
import ha.org.hk.memms.service.MemmsWorkOrderFileService;
import ha.org.hk.memms.service.ServiceEventService;
import ha.org.hk.memms.service.WorkOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/work_order")
public class MemmsWorkOrderController {
    @Autowired
    private WorkOrderService workOrderService;
    @Autowired
    private ServiceEventService serviceEventService;
    @Autowired
    private MemmsWorkOrderFileService memmsWorkOrderFileService;

    @PostMapping("/get")
    public Result<WorkOrderInfo> getWorkOrderInfo(@RequestBody WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        // Create a new instance of WorkOrderInfo to hold the work order details
        WorkOrderInfo workOrderInfo = new WorkOrderInfo();

        // Retrieve the work order information based on the provided work order number
        workOrderInfo = workOrderService.getWorkOrderInfo(workOrderNumberReq);

        // Insert service event statistics related to the retrieved work order
        serviceEventService.insertSeviceEventStat(workOrderInfo);

        // Return the retrieved work order information wrapped in a success response
        return Result.success(workOrderInfo);
    }

    @PostMapping("/get/all")
    public Result<List<WorkOrderInfo>> getWorkOrderInfoList(@RequestBody MaintenanceBodyReq maintenanceBodyReq) throws GenericException {
        // Initialize a list to store work order information
        List<WorkOrderInfo> workOrderInfo = new ArrayList<WorkOrderInfo>();

        // Retrieve the list of work order information based on the provided maintenance body request
        workOrderInfo = workOrderService.getWorkOrderInfoList(maintenanceBodyReq);

        // Log service event statistics for the retrieved work orders
        serviceEventService.insertSeviceEventStat(workOrderInfo);

        // Return the list of work order information wrapped in a success response
        return Result.success(workOrderInfo);
    }

    @PostMapping("/get/filter")
    public Result<WorkOrderFilterResponse> getWorkOrderInfoList(@RequestBody WorkOrderFilter filter) throws GenericException {
        // Create a new instance of WorkOrderFilterResponse to hold the filtered work order information
        WorkOrderFilterResponse workOrderInfo = new WorkOrderFilterResponse();

        // Retrieve the filtered list of work order information based on the provided filter criteria
        workOrderInfo = workOrderService.getFilteredWorkOrderInfoList(filter);

        // Enrich the filtered work order information with additional data about work order records
        workOrderInfo = memmsWorkOrderFileService.getWorkOrderNumbersWithRecords(workOrderInfo);

        // If the filtered work order information is not null, log service event statistics for the retrieved work orders
        if (workOrderInfo != null) {
            serviceEventService.insertSeviceEventStat(workOrderInfo.getWorkOrderInfoList());
        }

        // Return the filtered work order information wrapped in a success response
        return Result.success(workOrderInfo);
    }

    @PostMapping("/get/filterCount")
    public Result<Map<String, Long>> getWorkOrderInfoCount(@RequestBody WorkOrderFilter filter) throws GenericException {
        // Create a map to store the count of filtered work orders
        Map<String, Long> workOrderInfo = new HashMap<>();

        // Retrieve the count of work orders that match the provided filter criteria
        workOrderInfo = workOrderService.getFilteredWorkOrderCount(filter);

        // Return the count of filtered work orders wrapped in a success response
        return Result.success(workOrderInfo);
    }

    @PostMapping("/completion/submit") // Endpoint to submit the Work Order Completion form
    public Result<WorkOrderCompletionStatusResponse> submitWorkOrderCompletionForm(@RequestBody WorkOrderForm workOrderForm) throws JsonProcessingException {
        // Declare a variable to hold the response for the work order completion status
        WorkOrderCompletionStatusResponse workOrderStatusResponse = null;

        // Call the service layer to process the submitted work order completion form
        workOrderStatusResponse = workOrderService.submitWorkOrderCompletionForm(workOrderForm);

        // Return the processed work order completion status wrapped in a success response
        return Result.success(workOrderStatusResponse);
    }

    @PostMapping("/completion/view") // Endpoint to view the Work Order Completion form
    public Result<WorkOrderForm> viewWorkOrderCompletionForm(@RequestBody ViewWorkOrderFormRequest viewWorkOrderFormRequest) {
        // Declare a variable to hold the Work Order Completion form details
        WorkOrderForm workOrderForm = null;

        // Retrieve the Work Order Completion form details using the service layer
        workOrderForm = workOrderService.viewWorkOrderForm(viewWorkOrderFormRequest);

        // Return the retrieved Work Order Completion form wrapped in a success response
        return Result.success(workOrderForm);
    }

    @RoleCheck(accessRole = "Internal") // Annotation to enforce role-based access control, allowing only users with the "Internal" role to access this endpoint
    @PostMapping("/approve") // Endpoint to approve a work order completion
    public Result<WorkOrderCompletionStatusResponse> actionApprove(@RequestBody ActionConfirmationRequest actionConfirmationRequest) throws JsonProcessingException, GenericException {
        // Declare a variable to hold the response for the work order completion approval status
        WorkOrderCompletionStatusResponse workOrderStatusResponse = null;

        // Call the service layer to process the approval action for the provided work order
        workOrderStatusResponse = workOrderService.actionApprove(actionConfirmationRequest);

        // Return the processed approval status wrapped in a success response
        return Result.success(workOrderStatusResponse);
    }

    @RoleCheck(accessRole = "Internal") // Annotation to enforce role-based access control, allowing only users with the "Internal" role to access this endpoint
    @PostMapping("/return") // Endpoint to handle the final confirmation of a work order return
    public Result<WorkOrderCompletionStatusResponse> actionReturn(@RequestBody ActionConfirmationRequest actionConfirmationRequest) throws JsonProcessingException, GenericException {
        // Declare a variable to hold the response for the work order return confirmation status
        WorkOrderCompletionStatusResponse workOrderStatusResponse = null;

        // Call the service layer to process the return confirmation action for the provided work order
        workOrderStatusResponse = workOrderService.actionReturn(actionConfirmationRequest);

        // Return the processed return confirmation status wrapped in a success response
        return Result.success(workOrderStatusResponse);
    }

    @PostMapping("/approval/log") // Endpoint to retrieve the approval log records for a specific work order
    public Result<List<MemmsWorkOrderApprovalLog>> getApprovalLogRecord(@RequestBody WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        // Fetch the approval log records for the given work order number using the service layer
        return Result.success(workOrderService.getApprovalLogRecord(workOrderNumberReq.getWorkOrderNumber()));
    }

    @PostMapping("/file/upload") // Endpoint to upload a file associated with a work order
    public Result<WOFileInfo> uploadWorkOrderFile(String file_name, @RequestPart MultipartFile file) {
        // Declare a variable to hold the information of the uploaded work order file
        WOFileInfo woFileInfo = null;

        try {
            // Call the service layer to handle the file upload process
            woFileInfo = workOrderService.uploadWOFile(file_name, file);
        } catch (Exception e) {
            // Print the stack trace for debugging purposes in case of an error
            e.printStackTrace();

            // Return an error response indicating that the file upload failed
            Result.error("File Upload Error");
        }

        // Return the details of the successfully uploaded file wrapped in a success response
        return Result.success(woFileInfo);
    }

    @PostMapping("/file/download") // Endpoint to download a file associated with a work order
    public void downLoadWorkOrderFile(HttpServletResponse response, @RequestParam int fileId) throws IOException, GenericException {
        workOrderService.downloadFile(fileId, response);
    }

    @PostMapping("/file/delete") // Endpoint to delete a file associated with a work order
    public Result deleteWorkOrderFile(@RequestParam int fileId) throws IOException, GenericException {
        // Declare a variable to hold the file attachment details (currently unused)
        Attachment serviceEventFile = null;

        // Call the service layer to delete the file associated with the provided file ID
        workOrderService.deleteFile(fileId);

        // Return a success response indicating that the file deletion is completed
        return Result.success("File delete completed");
    }

    @PostMapping("/accessBadge") // Endpoint to retrieve an access badge for a work order
    public Result<AccessBadge> getAccessBadge(@RequestBody AccessBadgeRequest payload) {
        // Declare a variable to hold the access badge details
        AccessBadge accessBadge = null;

        // Call the service layer to fetch the access badge based on the provided request payload
        accessBadge = workOrderService.getAccessBadge(payload);

        // Return the retrieved access badge wrapped in a success response
        return Result.success(accessBadge);
    }

    /**
     * Retrieves multiple checkout information based on the provided request payload.
     *
     * @param multipleCheckoutInformationRequest The request object containing the details needed to fetch multiple checkout information.
     * @return A Result object containing a list of MultipleCheckoutInformationResponse objects.
     * @throws Exception If an error occurs while processing the request.
     */
    @PostMapping("/multipleCheckoutInformation")
    public Result<List<MultipleCheckoutInformationResponse>> checkoutInformationRequestResult (@RequestBody List<MultipleCheckoutInformationRequest> multipleCheckoutInformationRequest) throws Exception {
        // Initialize the response list to store the checkout information
        List<MultipleCheckoutInformationResponse> multipleCheckoutInformationResponse = null;

        // Fetch the multiple checkout information using the service layer
        multipleCheckoutInformationResponse = workOrderService.getMultipleCheckoutInformation(multipleCheckoutInformationRequest);

        // Return the fetched information wrapped in a success response
        return Result.success(multipleCheckoutInformationResponse);
    }

    @PostMapping("/get2DBarcode")
        public Result<String> checkoutInformationRequestResult (@RequestParam String barcode1D) throws Exception {
        // Initialize the response list to store the checkout information
        String barcode2D  = null;

        // Fetch the multiple checkout information using the service layer
        barcode2D = workOrderService.get2Dbarcode(barcode1D);

        // Return the fetched information wrapped in a success response
        return Result.success(barcode2D);
    }

}
