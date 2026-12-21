package dev.hireben.spring.web.demo.callback.property;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("callback")
public record CallbackProperties(
    Cache cache) {

  public record Cache(
      Duration maxAge) {
  }

}
