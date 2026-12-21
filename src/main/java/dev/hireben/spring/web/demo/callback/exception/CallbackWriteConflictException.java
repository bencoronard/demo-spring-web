package dev.hireben.spring.web.demo.callback.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import dev.hireben.spring.web.demo.callback.exception.api.CallbackException;

@ResponseStatus(HttpStatus.CONFLICT)
public class CallbackWriteConflictException extends CallbackException {

  private static final String CODE = "WRITE_CONFLICTED";

  public CallbackWriteConflictException(Long id) {
    super(CODE, new Object[] { id });
  }

}
