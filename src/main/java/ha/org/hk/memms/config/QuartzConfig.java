package ha.org.hk.memms.config;
import ha.org.hk.memms.scheduledtask.DeleteBarcode1DTask;
import ha.org.hk.memms.scheduledtask.RefreshEAMWorkOrder;
import ha.org.hk.memms.scheduledtask.UploadErpWorkOrder;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;


@Configuration
@EnableScheduling
public class QuartzConfig {
    @Value("${spring.quartz.getEAP.job-frequency}")
    private int getJobFrequency ;
    @Value("${spring.quartz.job-rerun}")
    private boolean jobRerun;
    @Value("${spring.quartz.uploadERP.job-frequency}")
    private int uploadERPJobFrequency ;

    @Bean
    public JobDetail refreshEAPWorkOrderJob() {
        return JobBuilder.newJob(RefreshEAMWorkOrder.class)
                .withIdentity("refreshEAPWorkOrderJob")
                .storeDurably()
                .requestRecovery(jobRerun)
                .build();
    }

    @Bean
    public Trigger refreshEAPWorkOrderTrigger() {
        SimpleScheduleBuilder scheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                                                                     .withIntervalInMinutes(getJobFrequency)
                                                                     .repeatForever();

        return TriggerBuilder.newTrigger()
                .forJob(refreshEAPWorkOrderJob())
                .withIdentity("refreshEAPWorkOrderTrigger")
                .withSchedule(scheduleBuilder)
                .build();
    }

    @Bean
    public JobDetail uploadERPWorkOrderJob() {
        return JobBuilder.newJob(UploadErpWorkOrder.class)
                .withIdentity("UploadErpWorkOrder")
                .storeDurably()
                .requestRecovery(jobRerun)
                .build();
    }

    @Bean
    public Trigger uploadERPWorkOrderTrigger() {
        SimpleScheduleBuilder scheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                .withIntervalInMinutes(uploadERPJobFrequency)
                .repeatForever();

        return TriggerBuilder.newTrigger()
                .forJob(uploadERPWorkOrderJob())
                .withIdentity("uploadERPWorkOrderTrigger")
                .withSchedule(scheduleBuilder)
                .build();
    }

    @Bean
    public JobDetail deleteBarcode1DJob() {
        return JobBuilder.newJob(DeleteBarcode1DTask.class)
                .withIdentity("deleteBarcode1DJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger deleteBarcode1DTrigger() {
        SimpleScheduleBuilder scheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                .withIntervalInHours(24) // Every 1 day
                .repeatForever();

        return TriggerBuilder.newTrigger()
                .forJob(deleteBarcode1DJob())
                .withIdentity("deleteBarcode1DTrigger")
                .withSchedule(scheduleBuilder)
                .build();
    }

}
