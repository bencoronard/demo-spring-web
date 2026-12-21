package dev.hireben.spring.web.demo.callback.repository;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;
import dev.hireben.spring.web.demo.callback.entity.Callback;
import dev.hireben.spring.web.demo.callback.exception.CallbackNotFoundException;
import dev.hireben.spring.web.demo.callback.exception.CallbackWriteConflictException;
import dev.hireben.spring.web.demo.callback.repository.api.CallbackRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
class CallbackRepositoryImpl implements CallbackRepository {

  private final CallbackJpaRepository repository;

  @Override
  public Callback findById(Long id) {
    return repository.findById(id).orElseThrow(() -> new CallbackNotFoundException(id));
  }

  @Override
  public Slice<Callback> findAll(Pageable pageable) {
    return repository.findAllBy(pageable);
  }

  @Override
  public Callback save(Callback callback) {
    try {
      return repository.save(callback);
    } catch (OptimisticLockingFailureException e) {
      throw new CallbackWriteConflictException(callback.getId());
    }
  }

  @Override
  public void delete(Callback callback) {
    try {
      repository.delete(callback);
    } catch (OptimisticLockingFailureException e) {
      throw new CallbackWriteConflictException(callback.getId());
    }
  }

}
