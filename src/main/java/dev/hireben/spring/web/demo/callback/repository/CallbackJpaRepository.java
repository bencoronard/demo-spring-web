package dev.hireben.spring.web.demo.callback.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import dev.hireben.spring.web.demo.callback.entity.Callback;

interface CallbackJpaRepository extends JpaRepository<Callback, Long> {

  Slice<Callback> findAllBy(Pageable pageable);

}
