package in.getepay.scheduler;

import in.getepay.model.ScheduledJob;
import in.getepay.repository.ScheduledJobRepository;
import org.quartz.*;
import org.quartz.impl.triggers.SimpleTriggerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * DB-driven job scheduler:
 * - reads scheduled_jobs (enabled=1) at startup
 * - validates cron expressions (uses CronExpression.isValidExpression)
 * - falls back to SimpleTrigger using interval_seconds if cron invalid or absent
 * - logs and skips jobs that cannot be scheduled
 *
 * IMPORTANT: this class is defensive and will not fail application startup
 * if a job has invalid configuration. It will attempt to schedule all valid jobs.
 */
@Component
public class DbJobScheduler implements ApplicationListener<ContextRefreshedEvent> {

    private static final Logger log = LoggerFactory.getLogger(DbJobScheduler.class);

    @Autowired
    private ScheduledJobRepository scheduledJobRepository;

    @Autowired
    private Scheduler scheduler;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        log.info("DbJobScheduler starting - loading jobs from DB");
        List<ScheduledJob> jobs = scheduledJobRepository.findByEnabled(1);
        if (jobs == null || jobs.isEmpty()) {
            log.info("No enabled scheduled_jobs found.");
            return;
        }

        for (ScheduledJob sj : jobs) {
            try {
                scheduleJob(sj);
            } catch (Exception e) {
                // DO NOT rethrow - log and continue scheduling the remaining jobs
                log.error("Failed to schedule job id={} name={} : {}", sj.getId(), sj.getJobName(), e.getMessage(), e);
            }
        }
        log.info("DbJobScheduler finished scheduling jobs.");
    }

    /**
     * Schedule a single ScheduledJob. If cronExpression is present and valid, use CronTrigger.
     * Otherwise, if intervalSeconds is present (>0), use SimpleTrigger with repeat (forever or configured).
     *
     * @param sj scheduled job record
     * @throws SchedulerException when scheduling fails
     */
    public void scheduleJob(ScheduledJob sj) throws SchedulerException {
        if (sj == null) throw new IllegalArgumentException("scheduled job is null");

        String jobKeyName = "dbjob-" + sj.getId();
        JobKey jobKey = JobKey.jobKey(jobKeyName, "dbjobs");

        // delete existing job if present (replace on startup)
        if (scheduler.checkExists(jobKey)) {
            log.info("Replacing existing job {}", jobKey);
            scheduler.deleteJob(jobKey);
        }

        // Build JobDetail (DbDrivenJob is the generic job that will execute types)
        JobDetail jobDetail = JobBuilder.newJob(in.getepay.scheduler.DbDrivenJob.class)
                .withIdentity(jobKey)
                .usingJobData("scheduledJobId", sj.getId())
                .storeDurably(false)
                .build();

        Trigger trigger = null;

        String cronExpr = (sj.getCronExpression() == null ? null : sj.getCronExpression().trim());
        Integer intervalSeconds = sj.getIntervalSeconds();

        if (cronExpr != null && !cronExpr.isEmpty()) {
            // Validate cron expression first
            boolean validCron = org.quartz.CronExpression.isValidExpression(cronExpr);
            if (validCron) {
                trigger = TriggerBuilder.newTrigger()
                        .forJob(jobDetail)
                        .withIdentity("trg-" + sj.getId(), "dbtriggers")
                        .withSchedule(CronScheduleBuilder.cronSchedule(cronExpr))
                        .build();
                log.info("Scheduled job id={} name={} with CRON [{}]", sj.getId(), sj.getJobName(), cronExpr);
            } else {
                log.warn("Invalid cron expression for job id={} cron='{}'. Will try fallback to intervalSeconds if configured.", sj.getId(), cronExpr);
            }
        }

        if (trigger == null) {
            // try fallback using intervalSeconds
            int interval = (intervalSeconds == null || intervalSeconds <= 0) ? 0 : intervalSeconds;
            if (interval > 0) {
                SimpleScheduleBuilder ssb = SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(interval)
                        .repeatForever();
                trigger = TriggerBuilder.newTrigger()
                        .forJob(jobDetail)
                        .withIdentity("trg-" + sj.getId(), "dbtriggers")
                        .withSchedule(ssb)
                        .startNow()
                        .build();
                log.info("Scheduled job id={} name={} with simple interval {} seconds", sj.getId(), sj.getJobName(), interval);
            } else {
                log.warn("Job id={} name={} has no valid cron and no intervalSeconds; skipping scheduling.", sj.getId(), sj.getJobName());
            }
        }

        if (trigger != null) {
            scheduler.scheduleJob(jobDetail, trigger);
        }
    }
}
