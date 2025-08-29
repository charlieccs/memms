package ha.org.hk.memms.controller;

import ha.org.hk.memms.exception.GenericException;
import ha.org.hk.memms.pojo.entity.Document;
import ha.org.hk.memms.pojo.entity.MBM;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.SearchCriteria;
import ha.org.hk.memms.pojo.vo.SearchResult;
import ha.org.hk.memms.service.MBMService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.concurrent.CompletableFuture;


@RestController
@RequestMapping("/mbm")
@Slf4j
public class MBMController extends BaseController {

    @Autowired
    MBMService mbmService;

    @PostMapping("/search")
    public Result<SearchResult> search(@RequestBody SearchCriteria searchCriteria) {
        SearchResult searchResults = null;
        try {
            searchResults = mbmService.search(searchCriteria);
        } catch (GenericException e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }
        return Result.success(searchResults);
    }

    @GetMapping("/records")
    public Result<List<Document>> findRecordByMbmId(@RequestParam(value = "mbmId") Integer mbmId) {
        List<Document> recordList = mbmService.findRecordByMbmId(mbmId);
        return Result.success(recordList);
    }

    @PostMapping("/erp/records/check")
    public Result<List<MBM>> findRecordByCreatedBy(@RequestParam(value = "createdBy") String createdBy){
        List<MBM> recordList = mbmService.getMbmListByCreateBy(createdBy);
        return Result.success(recordList);
    }

    @PostMapping("/erp/records/delete")
    public Result deleteRecordByCreatedBy(@RequestParam(value = "createdBy") String createdBy){
        mbmService.deleteMbmByCreatedBy(createdBy);
        return Result.success("Delete completed");
    }


    @PostMapping("/erp/refresh")
    public Result refreshMbmRecord (){
        try{
            CompletableFuture.runAsync(()->{
                        try {
                            System.out.println("ERP refresh start");
                            mbmService.refreshRecordFromErp();
                            System.out.println("ERP refresh end");
                        } catch (GenericException e) {
                            e.printStackTrace();
                            System.out.println("ERP refresh failed!!");
                            throw new RuntimeException(e);
                        } catch (ParseException e) {
                            e.printStackTrace();
                            System.out.println("ERP refresh failed!!");
                            throw new RuntimeException(e);
                        }
                    }
            );
            return Result.success("ERP Refresh service started");
        } catch (Exception e) {
            log.error(e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}