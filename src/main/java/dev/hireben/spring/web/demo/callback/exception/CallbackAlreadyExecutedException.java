package dev.hireben.spring.web.demo.callback.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import dev.hireben.spring.web.demo.callback.exception.api.CallbackException;

@ResponseStatus(HttpStatus.CONFLICT)
public class CallbackAlreadyExecutedException extends CallbackException {

  private static final String CODE = "ALREADY_EXECUTED";

  public CallbackAlreadyExecutedException(Long id, Instant executedAt) {
    super(CODE, new Object[] { id, executedAt.toString() });
  }

}
