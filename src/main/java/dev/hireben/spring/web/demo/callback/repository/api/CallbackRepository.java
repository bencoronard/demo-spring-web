package dev.hireben.spring.web.demo.callback.repository.api;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import dev.hireben.spring.web.demo.callback.entity.Callback;

public interface CallbackRepository {

  Callback findById(Long id);

  Slice<Callback> findAll(Pageable pageable);

  Callback save(Callback callback);

  void delete(Callback callback);

}
