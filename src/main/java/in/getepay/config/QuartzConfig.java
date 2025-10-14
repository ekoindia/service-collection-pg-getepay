package in.getepay.config;

import in.getepay.scheduler.RefundJob;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

import javax.sql.DataSource;
import java.util.TimeZone;

/**
 * Quartz configuration. Uses AutowiringSpringBeanJobFactory so Quartz job instances
 * are autowired with Spring-managed beans. Exposes SchedulerFactoryBean and Scheduler,
 * and configures the factory to use the application's DataSource so triggers/jobs
 * persist into the existing qrtz_* tables.
 */
@Configuration
public class QuartzConfig {

    @Autowired
    private ApplicationContext applicationContext;

    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(DataSource dataSource) {
        SchedulerFactoryBean factory = new SchedulerFactoryBean();

        // autowire Quartz job instances with Spring beans
        AutowiringSpringBeanJobFactory jobFactory = new AutowiringSpringBeanJobFactory();
        jobFactory.setApplicationContext(applicationContext);
        factory.setJobFactory(jobFactory);

        // provide the Spring DataSource so Quartz can persist triggers/jobs
        factory.setDataSource(dataSource);

        // keep existing sensible settings
        factory.setOverwriteExistingJobs(true);
        factory.setStartupDelay(10);
        factory.setWaitForJobsToCompleteOnShutdown(true);

        // Optional: tune thread pool and other properties via factory.setSchedulerName / setQuartzProperties

        return factory;
    }

    /**
     * Expose Scheduler bean so other components can schedule jobs programmatically.
     * @param factory the SchedulerFactoryBean created above
     * @return Scheduler instance
     * @throws SchedulerException when scheduler cannot be obtained
     */
    @Bean
    public Scheduler scheduler(SchedulerFactoryBean factory) throws SchedulerException {
        Scheduler scheduler = factory.getScheduler();
        // job factory already set on factory; this ensures context is ready
        return scheduler;
    }

    // Define the RefundJob detail (existing behavior preserved)
    @Bean
    public org.quartz.JobDetail refundJobDetail() {
        return org.quartz.JobBuilder.newJob(RefundJob.class)
                .withIdentity("RefundJob", "RefundGroup")
                .storeDurably()
                .build();
    }

    // Define the RefundJob Trigger (runs every 10 seconds) - kept for backward compatibility
    @Bean
    public org.quartz.Trigger refundJobTrigger(org.quartz.JobDetail refundJobDetail) {
        return org.quartz.TriggerBuilder.newTrigger()
                .forJob(refundJobDetail)
                .withIdentity("RefundTrigger", "RefundGroup")
                .withSchedule(org.quartz.CronScheduleBuilder.cronSchedule("0/10 * * * * ?")
                        .inTimeZone(TimeZone.getTimeZone("Asia/Kolkata")))
                .build();
    }
}
