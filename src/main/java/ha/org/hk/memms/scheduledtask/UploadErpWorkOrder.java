package ha.org.hk.memms.scheduledtask;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ha.org.hk.memms.pojo.entity.QuartzControl;
import ha.org.hk.memms.pojo.vo.request.ErpEamWorkOrderGet;
import ha.org.hk.memms.repository.QuartzControlRepository;
import ha.org.hk.memms.service.ErpWebservice;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;

import java.util.Calendar;
import java.util.Date;

import static ha.org.hk.memms.enumdata.ScheduleJobStatus.*;

@Controller
@DisallowConcurrentExecution
public class UploadErpWorkOrder extends QuartzJobBean {
    @Autowired
    ErpWebservice erpWebservice;
    @Autowired
    private QuartzControlRepository quartzControlRepository;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        System.out.println("Upload ERP Work Order");
        run("UploadErpWorkOrder");
    }
    private void run (String jobName) {
        QuartzControl scheduleJob = quartzControlRepository.findByJobName(jobName);

        if (ObjectUtils.isEmpty(scheduleJob)){
            System.out.println("schedule job does not have related config value");
        }else{
            scheduleJob.setLastUpdateTime(new Date());
            scheduleJob.setStatus(IN_PROGRESS.ordinal());
            quartzControlRepository.save(scheduleJob);

            try{
                erpWebservice.uploadErpWorkOrder();
                erpWebservice.uploadErpWorkOrderFile();
                scheduleJob.setStatus(COMPLETED.ordinal());
                quartzControlRepository.save(scheduleJob);
            }catch(Exception e){
                scheduleJob.setStatus(FAILED.ordinal());
                scheduleJob.setDetails("Runtime error");
                quartzControlRepository.save(scheduleJob);
            }
        }
    }

}
