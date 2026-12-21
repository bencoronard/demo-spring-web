package dev.hireben.spring.web.demo.common.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
class ClientConfiguration {

  @Bean
  RestClient restClient(RestClient.Builder builder) {
    return builder.build();
  }

}
