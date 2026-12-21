package dev.hireben.spring.web.demo.callback.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import dev.hireben.spring.web.demo.callback.exception.api.CallbackException;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CallbackNotFoundException extends CallbackException {

  private static final String CODE = "NOT_FOUND";

  public CallbackNotFoundException(Long id) {
    super(CODE, new Object[] { id });
  }

}
