package ha.org.hk.memms.controller;

import ha.org.hk.memms.pojo.entity.MaintStaffQualify;
import ha.org.hk.memms.pojo.vo.Result;
import ha.org.hk.memms.pojo.vo.request.maintStaffQualifyCreateUpdateRequest;
import ha.org.hk.memms.service.MaintStaffQualifyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/maintStaffQualify")
@Slf4j
public class MaintStaffQualifyController {

    @Autowired
    private MaintStaffQualifyService maintStaffQualifyService;

    @PostMapping("/create")
    public Result<MaintStaffQualify> createQualify(@RequestBody maintStaffQualifyCreateUpdateRequest qualify) {
        try {
            MaintStaffQualify createdQualify = maintStaffQualifyService.save(qualify);
            return Result.success(createdQualify);
        } catch (Exception e) {
            log.error("Error creating qualify", e);
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update/{id}") //
    public Result<MaintStaffQualify> updateQualify(@RequestBody maintStaffQualifyCreateUpdateRequest qualify, @PathVariable Integer id) {
        try {
            MaintStaffQualify updatedQualify = maintStaffQualifyService.update(qualify, id);
            return Result.success(updatedQualify);
        } catch (Exception e) {
            log.error("Error updating qualify", e);
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteQualify(@PathVariable Integer id) {
        try {
            maintStaffQualifyService.delete(id);
            return Result.success();
        } catch (Exception e) {
            log.error("Error deleting qualify", e);
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/read/{staffId}")
    public Result<List<MaintStaffQualify>> readQualify(@PathVariable Integer staffId) {
        try {
            List<MaintStaffQualify> qualifies = maintStaffQualifyService.findByStaffId(staffId);
            return Result.success(qualifies);
        } catch (Exception e) {
            log.error("Error reading qualify", e);
            return Result.error(e.getMessage());
        }

/*    @GetMapping("/list")
    public Result<List<MaintStaffQualify>> listQualifies() {
        try {
            List<MaintStaffQualify> qualifies = maintStaffQualifyService.findAll();
            return Result.success(qualifies);
        } catch (Exception e) {
            log.error("Error listing qualifies", e);
            return Result.error(e.getMessage());
        }
    }*/
    }
}
