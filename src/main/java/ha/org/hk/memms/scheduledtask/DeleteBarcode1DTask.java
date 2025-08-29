package ha.org.hk.memms.scheduledtask;

import ha.org.hk.memms.pojo.entity.QuartzControl;
import ha.org.hk.memms.repository.Barcode1dRepository;
import ha.org.hk.memms.repository.QuartzControlRepository;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;

import javax.transaction.Transactional;
import java.util.Date;

import static ha.org.hk.memms.enumdata.ScheduleJobStatus.*;

@Controller
@DisallowConcurrentExecution
@Slf4j
public class DeleteBarcode1DTask extends QuartzJobBean {

    @Autowired
    private Barcode1dRepository barcode1DRepository;

    @Autowired
    private QuartzControlRepository quartzControlRepository;

    @Transactional
    @Override
    public void executeInternal(JobExecutionContext context){
        String jobName = "DeleteBarcode1DTask";
        QuartzControl scheduleJob = quartzControlRepository.findByJobName(jobName);

        if (ObjectUtils.isEmpty(scheduleJob)) {
            log.info("Schedule job does not have related config value");
            return;
        }

        scheduleJob.setLastUpdateTime(new Date());
        scheduleJob.setStatus(IN_PROGRESS.ordinal());
        quartzControlRepository.save(scheduleJob);

        try {
            log.info("Deleting all records from Barcode1DRepository...");
            Date oneDayAgo = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000); // 1 day in milliseconds
            barcode1DRepository.deleteByCreateDateTimeBefore(oneDayAgo);
            log.info("All records deleted successfully.");

            scheduleJob.setStatus(COMPLETED.ordinal());
            scheduleJob.setDetails("Success");
        } catch (Exception e) {
            scheduleJob.setStatus(FAILED.ordinal());
            scheduleJob.setDetails("Error: " + e.getMessage());
            e.printStackTrace();
        }

        quartzControlRepository.save(scheduleJob);
    }
}