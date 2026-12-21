package dev.hireben.spring.web.demo.callback.exception.api;

import dev.hireben.spring.web.demo.common.exception.api.ApplicationException;

public abstract class CallbackException extends ApplicationException {

  protected CallbackException(String code) {
    super(code);
  }

  protected CallbackException(String code, Object[] arguments) {
    super(code, arguments);
  }

  @Override
  public String getMessageCodePrefix() {
    return "callback";
  }

}
