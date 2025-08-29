package ha.org.hk.memms.scheduledtask;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ha.org.hk.memms.enumdata.ScheduleJobStatus;
import ha.org.hk.memms.pojo.entity.QuartzControl;
import ha.org.hk.memms.pojo.vo.request.ErpEamWorkOrderGet;
import ha.org.hk.memms.repository.QuartzControlRepository;
import ha.org.hk.memms.service.EamWorkOrderService;
import ha.org.hk.memms.service.ErpWebservice;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import static  ha.org.hk.memms.enumdata.ScheduleJobStatus.*;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

@Controller
@DisallowConcurrentExecution
@Slf4j
public class RefreshEAMWorkOrder extends QuartzJobBean {
    @Autowired
    ErpWebservice erpWebservice;
    @Autowired
    private QuartzControlRepository quartzControlRepository;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        System.out.println("Refresh EAM Work Order");
        run("RefreshEAMWorkOrder");
    }

    private void run (String jobName) {
        ErpEamWorkOrderGet get = null;
        QuartzControl scheduleJob = quartzControlRepository.findByJobName(jobName);

        if (ObjectUtils.isEmpty(scheduleJob) || ObjectUtils.isEmpty(scheduleJob.getInput())){
            System.out.println("schedule job does not have related config value");
        }else{
            try {
                get = new ObjectMapper().readValue(scheduleJob.getInput(), ErpEamWorkOrderGet.class);
            } catch (JsonProcessingException e) {
                scheduleJob.setDetails("Input format not correct");
                e.printStackTrace();
                return;
            }
            scheduleJob.setStatus(IN_PROGRESS.ordinal());
            quartzControlRepository.save(scheduleJob);

            Date endDate = new Date();
            Calendar jobStartTime = Calendar.getInstance();
            jobStartTime.setTime(scheduleJob.getLastUpdateTime());
            jobStartTime.add(jobStartTime.MINUTE, -5);
            DateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
            get.setP_IN_LAST_UPD_DATE_FROM(dateFormat.format(jobStartTime.getTime()));

            log.info("RefreshEAMWorkOrder ---start date "+dateFormat.format(jobStartTime.getTime()));
            try{
                erpWebservice.updateEamWorkOrder(get);
                scheduleJob.setStatus(COMPLETED.ordinal());
                scheduleJob.setLastUpdateTime(endDate);
                scheduleJob.setDetails("Success");
                quartzControlRepository.save(scheduleJob);
            }catch(Exception e){
                e.printStackTrace();
                scheduleJob.setStatus(FAILED.ordinal());
                scheduleJob.setDetails(e.getMessage());
                quartzControlRepository.save(scheduleJob);
            }
        }
    }
}
