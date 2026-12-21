package dev.hireben.spring.web.demo.callback.repository;

import java.util.Date;

import org.quartz.JobBuilder;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.TriggerBuilder;
import org.springframework.stereotype.Repository;

import dev.hireben.spring.web.demo.callback.entity.Callback;
import dev.hireben.spring.web.demo.callback.entity.CallbackJob;
import dev.hireben.spring.web.demo.callback.repository.api.JobRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
class JobRepositoryImpl implements JobRepository {

  private final Scheduler repository;

  @Override
  public void save(Callback callback) {
    try {
      repository.scheduleJob(
          JobBuilder.newJob(CallbackJob.class)
              .withIdentity(callback.getId().toString())
              .build(),
          TriggerBuilder.newTrigger()
              .startAt(Date.from(callback.getToExecuteAt()))
              .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                  .withRepeatCount(0)
                  .withMisfireHandlingInstructionFireNow())
              .build());
    } catch (SchedulerException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deleteById(Long id) {
    try {
      repository.deleteJob(new JobKey(id.toString()));
    } catch (SchedulerException e) {
      throw new IllegalStateException(e);
    }
  }

}
