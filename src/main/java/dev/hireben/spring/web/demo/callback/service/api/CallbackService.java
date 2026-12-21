package dev.hireben.spring.web.demo.callback.service.api;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import dev.hireben.spring.web.demo.callback.entity.Callback;

public interface CallbackService {

  Callback retrieve(Long id);

  Slice<Callback> list(Pageable pageable);

  Callback create(Callback callback);

  void update(Callback callback);

  void remove(Callback callback);

}
