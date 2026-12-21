package dev.hireben.spring.web.demo.callback.service;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.hireben.spring.web.demo.callback.entity.Callback;
import dev.hireben.spring.web.demo.callback.repository.api.CallbackRepository;
import dev.hireben.spring.web.demo.callback.repository.api.JobRepository;
import dev.hireben.spring.web.demo.callback.service.api.CallbackService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class CallbackServiceImpl implements CallbackService {

  private final CallbackRepository callbackRepository;
  private final JobRepository jobRepository;

  @Override
  @Transactional(readOnly = true)
  public Callback retrieve(Long id) {
    return callbackRepository.findById(id);
  }

  @Override
  @Transactional(readOnly = true)
  public Slice<Callback> list(Pageable pageable) {
    return callbackRepository.findAll(pageable);
  }

  @Override
  @Transactional
  public Callback create(Callback callback) {
    Callback entity = callbackRepository.save(callback);
    jobRepository.save(entity);
    return entity;
  }

  @Override
  @Transactional
  public void update(Callback callback) {
    jobRepository.deleteById(callback.getId());
    jobRepository.save(callback);
    callbackRepository.save(callback);
  }

  @Override
  @Transactional
  public void remove(Callback callback) {
    callbackRepository.delete(callback);
    jobRepository.deleteById(callback.getId());
  }

}
