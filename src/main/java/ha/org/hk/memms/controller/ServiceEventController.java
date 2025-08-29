package ha.org.hk.memms.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.vo.Attachment;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.request.*;
import ha.org.hk.memms.pojo.vo.response.*;
import ha.org.hk.memms.service.ServiceEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RequestMapping("/serviceEvent")
@RestController
@Slf4j
public class ServiceEventController {

    @Autowired
    private ServiceEventService serviceEventService;

    @PostMapping(value = "/get/all")
    public Result<ServiceEventGetAllResponse> getAll(@RequestBody WorkOrderNumberReq workOrderNumberReq) throws GenericException {
        return Result.success(serviceEventService.getAllSE(workOrderNumberReq));
    }

    /**
     * Handles the check-in process for a service event.
     *
     * This method processes the request to check in a service event by delegating
     * the operation to the service layer. The service layer performs the business logic
     * for validating and updating the service event details.
     *
     * @param workOrderCheckInRequest The request object containing the details required
     *                                to check in the service event, including the asset number.
     * @return A `Result` object containing the `ServiceEventRecord` of the checked-in service event.
     * @throws GenericException If an error occurs during the check-in process.
     */
    @PostMapping(value = "/checkin") // ServiceEvent Check in (Scan Barcode)
    public Result<ServiceEventRecord> checkIn(@RequestBody WorkOrderCheckInRequest workOrderCheckInRequest) throws GenericException {
        return Result.success(serviceEventService.checkIn(workOrderCheckInRequest));
    }

    @PostMapping(value = "/haInfoConstructor")
    public Result<ServiceEventConfirm> haInfoConstructor(@RequestBody WorkOrderCheckInRequest workOrderCheckInRequest) throws GenericException { //Input add AssetNumber
        try{
            ServiceEventRecord serviceEventRecord = serviceEventService.checkIn(workOrderCheckInRequest);
            ServiceEventSubmitReq serviceEventSubmitReq = new ServiceEventSubmitReq();
            serviceEventSubmitReq.setSeNum(serviceEventRecord.getSeNum());
            serviceEventSubmitReq.setSeRemark(workOrderCheckInRequest.getSeRemark());
            serviceEventSubmitReq.setCanUpdate(false);
            serviceEventSubmitReq.setInfoType(workOrderCheckInRequest.getInfoType());
            serviceEventSubmitReq.setFileId(Collections.emptyList());
            return Result.success(serviceEventService.submitServiceEventForm(serviceEventSubmitReq));


        } catch (Exception e) {
            log.error("Error in haInfoConstructor: ", e);
            return Result.error("Error in haInfoConstructor: " + e.getMessage());
        }
    }

    /**
     * Handles the check-in process for a workshop service event.
     *
     * This method processes the request to check in a workshop service event.
     * It delegates the operation to the service layer, which performs the business logic
     * for validating and updating the service event details.
     *
     * @param workOrderCheckInRequest The request object containing the details required
     *                                to check in the workshop service event, including the asset number.
     * @return A `Result` object containing the `ServiceEventRecord` of the checked-in service event.
     * @throws GenericException If an error occurs during the check-in process.
     */
    @PostMapping(value = "/workshop/checkin")
    public Result<List<ServiceEventRecord>> workshopCheckIn(@RequestBody WorkOrderCheckInRequest workOrderCheckInRequest) throws GenericException {
        return Result.success(serviceEventService.checkInWorkshopWorkOrderWithCascade(workOrderCheckInRequest));
    }

    @PostMapping(value = "/batchCheckInInformation") //ServiceEvent Batch Check in (Scan Barcode)
    public Result<BatchCheckInInformationResponse> batchCheckInInformation(@RequestParam Integer assetNumber) throws GenericException { //Input add AssetNumber
        return Result.success(serviceEventService.batchCheckInInformation(assetNumber));
    }

    @PostMapping(value = "/batchCheckIn") //ServiceEvent Batch Check in (Scan Barcode)
    public Result<List<ServiceEventRecord>> batchCheckIn(@RequestBody List<WorkOrderCheckInRequest> workOrderCheckInRequestList) throws GenericException { //Input add AssetNumber
        return Result.success(serviceEventService.batchCheckIn(workOrderCheckInRequestList));
    }

    @PostMapping(value = "/cancel") //ServiceEvent cancel
    public Result cancelServiceEvent(@RequestParam int seNum) throws GenericException {
        serviceEventService.cancelServiceEvent(seNum);
        return Result.success("Service event cancelled: (id) "+ seNum);
    }

    @PostMapping(value = "/submit") //ServiceEvent Save Data
    public Result<ServiceEventConfirm> submitServiceEventForm(@RequestBody ServiceEventSubmitReq serviceEventSubmitReq) throws GenericException, MessagingException, JsonProcessingException {
        return Result.success(serviceEventService.submitServiceEventForm(serviceEventSubmitReq));
    }

    @PostMapping(value = "/checkout/list")
        public Result<List<ServiceEventCheckoutList>> checkoutList(@RequestBody ServiceEventCheckoutListReq serviceEventCheckoutListReq){
        return Result.success(serviceEventService.checkoutList(serviceEventCheckoutListReq));
        }

    @PostMapping(value = "/checkout/list/count")
    public Result<ServiceEventCheckoutCount> checkoutListCount(){
        return Result.success(serviceEventService.checkoutListCount());
    }

    @PostMapping(value = "/checkoutConfirm") // ServiceEvent Check out (Scan Barcode)
    public Result<ServiceEventCheckout> checkoutConfirm(@RequestBody ServiceEventCheckoutConfirm serviceEventCheckoutConfirm) throws GenericException {
        return Result.success(serviceEventService.checkOutConfirm(serviceEventCheckoutConfirm));
    }

    @PostMapping(value = "/checkOutValidation")
    public Result<Boolean> checkOutValidation(@RequestParam Integer assetNumber, @RequestParam Integer workOrderNumber){
        boolean isNotValid = serviceEventService.validateCheckout(assetNumber, workOrderNumber);
        if (isNotValid) {
            return Result.success(true);
        } else {
            return Result.success(false); //No other CM Work Order in progress
        }
    }


    @PostMapping(value = "/performChecking") // Equipment Checking
    public Result<peformCheckoutResponse> performChecking(@RequestBody performCheckingRequest performCheckingRequest){
        return Result.success(serviceEventService.performChecking(performCheckingRequest));
    }

    @PostMapping(value = "/batchCheckout") // ServiceEvent Check out (Scan Barcode)
    public Result<String> batchCheckout(@RequestBody List<BatchCheckInRequest> batchCheckInRequestList) throws GenericException {
        return Result.success(serviceEventService.batchCheckOut(batchCheckInRequestList));
    }

    @PostMapping(value = "/view")
    public Result<ServiceEventView> view(@RequestBody ServiceEventViewReq serviceEventViewReq) throws GenericException {
        return Result.success(serviceEventService.view(serviceEventViewReq));
    }

    /**
     * Uploads a file associated with a specific service event.
     *
     * This method processes the request to upload a file for a given service event.
     * It performs the following steps:
     * 1. Checks if the `serviceEventId` is not null.
     * 2. Delegates the file upload operation to the service layer, which handles
     *    the business logic for saving the file and associating it with the service event.
     * 3. Catches any exceptions that occur during the upload process and returns an error response.
     * 4. Returns the uploaded file information wrapped in a success response.
     *
     * @param serviceEventId The unique identifier of the service event to associate the file with.
     * @param file_name The name of the file being uploaded.
     * @param file The file to be uploaded as a `MultipartFile` object.
     * @return A `Result` object containing the uploaded `ServiceEventFileInfo` or an error message.
     */
    @PostMapping("/file/upload")
    public Result<ServiceEventFileInfo> uploadServiceEventFile(String serviceEventId, String file_name, @RequestPart MultipartFile file){
        ServiceEventFileInfo serviceEventFileInfo = null;
        try{
            if(serviceEventId != null){
                serviceEventFileInfo = serviceEventService.uploadServiceEventFile(file_name, file, serviceEventId);
            }
        }catch(Exception e){
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
        return Result.success(serviceEventFileInfo);
    }

    @PostMapping("/file/download")
//    @ActionDone(actions = "Download service event file")
    public void downloadServiceEventFile(@RequestParam int fileId, HttpServletResponse response) throws IOException, GenericException {
        serviceEventService.downloadFile(fileId, response);
    }

    @PostMapping("/file/delete")
//    @ActionDone(actions = "Download service event file")
    public Result deleteServiceEventFile(@RequestParam int fileId) throws IOException, GenericException {
        Attachment serviceEventFile = null;
        serviceEventService.deleteFile(fileId);
        return Result.success("File delete completed");
    }

    /**
     * Creates a new workshop service event.
     *
     * This method processes the request to create a new workshop service event
     * by delegating the operation to the service layer. The created service event
     * record is returned wrapped in a success response.
     *
     * @param createWorkshopSeRequest The request object containing the details
     *                                required to create the workshop service event.
     * @return A Result object containing the created ServiceEventRecord.
     * @throws GenericException If an error occurs during the creation process.
     */
    @Transactional
    @PostMapping("/workshop/create")
    public Result<ServiceEventRecord> createWorkshopServiceEvent(@RequestBody CreateWorkshopSeRequest createWorkshopSeRequest) throws GenericException {
        ServiceEventRecord serviceEventRecord = null;
        serviceEventRecord = serviceEventService.createWorkshopServiceEvent(createWorkshopSeRequest);
        return Result.success(serviceEventRecord);
    }

    /**
     * Edits an existing workshop service event.
     *
     * This method processes the request to update the details of a workshop service event.
     * It delegates the operation to the service layer, which handles the business logic
     * for editing the service event. The updated service event record is returned wrapped
     * in a success response.
     *
     * @param editWorkshopSeRequest The request object containing the updated details
     *                              for the workshop service event.
     * @return A Result object containing the updated ServiceEventRecord.
     * @throws GenericException If an error occurs during the update process.
     */
    @PostMapping("/workshop/edit")
    public Result<ServiceEventRecord> editWorkshopServiceEvent(@RequestBody EditWorkshopSeRequest editWorkshopSeRequest) throws GenericException {
        // Delegate the edit operation to the service layer
        ServiceEventRecord serviceEventRecord = serviceEventService.editWorkshopServiceEvent(editWorkshopSeRequest);

        // Return the updated service event record wrapped in a success response
        return Result.success(serviceEventRecord);
    }

    /**
     * Updates the status of a workshop service event to "Await Return".
     *
     * This method processes the request to update the status of a service event
     * associated with the provided asset number. It delegates the actual processing
     * to the service layer and returns the result wrapped in a success response.
     *
     * @param assetNumber The unique identifier of the equipment asset whose service event
     *                    status needs to be updated to "Await Return".
     * @return A Result object containing a success message or the result of the operation.
     */
    @Transactional
    @PostMapping("/workshop/editAwaitReturn")
    public Result<String> editAwaitReturn(@RequestParam Integer assetNumber) {
        String result = null;
        result = serviceEventService.editAwaitReturn(assetNumber);
        return Result.success(result);
    }

    /**
     * Retrieves a list of workshop work orders associated with a specific asset number.
     *
     * This method fetches the workshop work order list for the given asset number
     * by delegating the request to the service layer. The result is returned
     * wrapped in a success response.
     *
     * @param assetNumber The unique identifier of the equipment asset for which the workshop work orders are to be retrieved.
     * @return A Result object containing the list of workshop work orders.
     * @throws GenericException If an error occurs during the retrieval process.
     */
    @PostMapping("/workshop/returnList")
    public Result<WorkshopWOList> returnWorkshopServiceEvent(@RequestParam Integer assetNumber) throws GenericException {
        WorkshopWOList workshopWOList = null;
        workshopWOList = serviceEventService.returnWorkshopServiceEvent(assetNumber);
        return Result.success(workshopWOList);
    }

    /**
     * Confirms the return process for a workshop service event.
     *
     * This method processes the confirmation of a workshop service event return
     * based on the provided request payload. It delegates the actual processing
     * to the service layer and returns the result wrapped in a success response.
     *
     * @param returnWorkshopSeRequest The request object containing the details
     *                                required to confirm the return of the workshop service event.
     * @return A Result object containing a success message or the result of the operation.
     * @throws GenericException If an error occurs during the return confirmation process.
     */
    @Transactional
    @PostMapping("/workshop/returnListConfirm")
    public Result<String> returnWorkshopServiceEventConfirm(@RequestBody ReturnWorkshopSeRequest returnWorkshopSeRequest) throws GenericException {
        String result = null;
        result = serviceEventService.returnWorkshopServiceEventConfirm(returnWorkshopSeRequest);
        return Result.success(result);
    }

    /**
     * Confirms the checkout process for a workshop service event.
     *
     * This method processes the confirmation of a workshop service event checkout
     * based on the provided request payload. It delegates the actual processing
     * to the service layer and returns the result wrapped in a success response.
     *
     * @param workshopConfirmCheckoutRequest The request object containing the details
     *                                       required to confirm the workshop service event checkout.
     * @return A Result object containing a success message or the result of the operation.
     * @throws GenericException If an error occurs during the checkout confirmation process.
     */
    @Transactional
    @PostMapping("/workshop/confirmCheckout")
    public Result<String> workshopServiceEventCheckout(@RequestBody WorkshopConfirmCheckoutRequest workshopConfirmCheckoutRequest) throws GenericException {
        String result = null;
        result = serviceEventService.workshopServiceEventCheckout(workshopConfirmCheckoutRequest);
        return Result.success(result);
    }

    /**
     * Generates a 1D barcode based on the provided input string.
     *
     * @param barcodeString The request object containing the string to be encoded into a barcode.
     * @return A Result object containing the generated barcode string.
     * @throws Exception If an error occurs during the barcode generation process.
     */
    @Transactional
    @PostMapping("/barcode1dGenerator")
    public Result<String> barcode1dGenerator(@RequestBody barcode1DRequest barcodeString) throws Exception {
        // Initialize the result variable to store the generated barcode
        String result = null;

        // Encode the input barcode string to ensure it is safe for transmission
        String encodedJson = URLEncoder.encode(barcodeString.getBarcodeString(), StandardCharsets.UTF_8.toString());

        // Call the service layer to generate the barcode using the encoded string
        result = serviceEventService.barcode1dGenerator(encodedJson, barcodeString.getBarcodeString());

        // Return the generated barcode wrapped in a success response
        return Result.success(result);
    }

}