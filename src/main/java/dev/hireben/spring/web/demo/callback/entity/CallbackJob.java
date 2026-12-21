package dev.hireben.spring.web.demo.callback.entity;

import java.time.Instant;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import dev.hireben.spring.web.demo.callback.exception.CallbackAlreadyExecutedException;
import dev.hireben.spring.web.demo.callback.repository.api.CallbackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Scope("prototype")
@RequiredArgsConstructor
public class CallbackJob extends QuartzJobBean {

  private static final int MAX_LENGTH_SUCCESSFUL_BODY = 200;
  private static final int MAX_LENGTH_ERROR_BODY = 1000;

  private final CallbackRepository repository;
  private final RestClient restClient;

  @Override
  protected void executeInternal(JobExecutionContext context) throws JobExecutionException {

    Long id = Long.valueOf(context.getJobDetail().getKey().getName());

    Callback entity = repository.findById(id);

    if (entity.getExecutedAt() != null) {
      throw new CallbackAlreadyExecutedException(id, entity.getExecutedAt());
    }

    RestClient.RequestBodySpec request = restClient.post()
        .uri(entity.getDestination());

    if (entity.getContentType() != null
        && !entity.getContentType().isBlank()
        && entity.getPayload() != null) {
      request.contentType(MediaType.parseMediaType(entity.getContentType()));
      request.body(entity.getPayload());
    }

    try {
      ResponseEntity<String> response = request.retrieve().toEntity(String.class);
      log.info("Callback job {} executed successfully: status={}, body={}",
          id,
          response.getStatusCode(),
          truncate(response.getBody(), MAX_LENGTH_SUCCESSFUL_BODY));
    } catch (RestClientResponseException e) {
      log.error("Callback job {} received error response: status={}, body={}",
          id,
          e.getStatusCode(),
          truncate(e.getResponseBodyAsString(), MAX_LENGTH_ERROR_BODY),
          e);
    } finally {
      entity.setExecutedAt(Instant.now());
      repository.save(entity);
    }
  }

  private static String truncate(String value, int maxLength) {
    if (value == null) {
      return null;
    }
    return value.length() <= maxLength ? value : value.substring(0, maxLength) + "... (truncated)";
  }

}
