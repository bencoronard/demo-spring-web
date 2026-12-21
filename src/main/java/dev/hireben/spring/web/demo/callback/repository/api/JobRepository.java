package dev.hireben.spring.web.demo.callback.repository.api;

import dev.hireben.spring.web.demo.callback.entity.Callback;

public interface JobRepository {

  void save(Callback callback);

  void deleteById(Long id);

}
