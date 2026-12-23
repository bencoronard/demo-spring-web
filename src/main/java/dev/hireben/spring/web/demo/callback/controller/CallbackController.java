package dev.hireben.spring.web.demo.callback.controller;

import java.net.URI;
import java.util.Base64;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import dev.hireben.spring.web.demo.callback.dto.CallbackDTO;
import dev.hireben.spring.web.demo.callback.entity.Callback;
import dev.hireben.spring.web.demo.callback.exception.CallbackAlreadyExecutedException;
import dev.hireben.spring.web.demo.callback.property.CallbackProperties;
import dev.hireben.spring.web.demo.callback.service.api.CallbackService;
import dev.hireben.spring.web.demo.common.annotation.api.AuthorizationHeader;
import dev.hireben.spring.web.demo.common.dto.Client;
import dev.hireben.spring.web.demo.common.exception.OperationDeniedException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/callbacks")
@RequiredArgsConstructor
class CallbackController {

  private final CallbackService service;
  private final CallbackProperties properties;

  @GetMapping("/{id}")
  ResponseEntity<CallbackDTO> retrieveHandler(
      @PathVariable Long id,
      WebRequest request,
      HttpServletResponse response) {

    Callback existing = service.retrieve(id);

    CacheControl cacheControl = CacheControl
        .maxAge(properties.cache().maxAge())
        .cachePublic()
        .mustRevalidate();

    if (request.checkNotModified(existing.getVersion().toString(), existing.getUpdatedAt().toEpochMilli())) {
      response.setHeader(HttpHeaders.CACHE_CONTROL, cacheControl.getHeaderValue());
      return null;
    }

    CallbackDTO.CallbackDTOBuilder builder = CallbackDTO.builder()
        .id(existing.getId())
        .version(existing.getVersion())
        .createdAt(existing.getCreatedAt())
        .updatedAt(existing.getUpdatedAt())
        .toExecuteAt(existing.getToExecuteAt())
        .executedAt(existing.getExecutedAt())
        .destination(URI.create(existing.getDestination()));

    if (existing.getContentType() != null
        && !existing.getContentType().isBlank()
        && existing.getPayload() != null
        && existing.getPayload().length != 0) {
      builder.contentType(MediaType.parseMediaType(existing.getContentType()));
      builder.payload(Base64.getEncoder().encodeToString(existing.getPayload()));
    }

    return ResponseEntity.ok()
        .eTag(existing.getVersion().toString())
        .lastModified(existing.getUpdatedAt())
        .cacheControl(cacheControl)
        .body(builder.build());
  }

  @GetMapping
  ResponseEntity<Slice<CallbackDTO>> listHandler(
      @PageableDefault(page = 0, size = 20) Pageable pageable) {

    Slice<Callback> callbacks = service.list(pageable);

    return ResponseEntity.ok(callbacks.map(entity -> CallbackDTO.builder()
        .id(entity.getId())
        .version(entity.getVersion())
        .createdAt(entity.getCreatedAt())
        .updatedAt(entity.getUpdatedAt())
        .toExecuteAt(entity.getToExecuteAt())
        .executedAt(entity.getExecutedAt())
        .destination(URI.create(entity.getDestination()))
        .contentType(entity.getContentType() != null && !entity.getContentType().isBlank()
            ? MediaType.parseMediaType(entity.getContentType())
            : null)
        .build()));
  }

  @PostMapping
  ResponseEntity<Void> createHandler(
      @AuthorizationHeader Client client,
      @Valid @RequestBody CallbackDTO body) {

    Callback.CallbackBuilder builder = Callback.builder()
        .createdBy(client.id())
        .toExecuteAt(body.toExecuteAt())
        .destination(body.destination().toString());

    if (body.contentType() != null
        && body.payload() != null
        && !body.payload().isBlank()) {
      builder.contentType(body.contentType().toString());
      builder.payload(Base64.getDecoder().decode(body.payload()));
    }

    Callback existing = service.create(builder.build());

    return ResponseEntity.created(
        ServletUriComponentsBuilder
            .fromCurrentRequestUri()
            .path("/{id}")
            .buildAndExpand(existing.getId())
            .toUri())
        .build();
  }

  @PutMapping("/{id}")
  ResponseEntity<Void> updateHandler(
      @PathVariable Long id,
      @AuthorizationHeader Client client,
      @Valid @RequestBody CallbackDTO body,
      WebRequest request) {

    Callback existing = service.retrieve(id);

    if (!existing.getCreatedBy().equals(client.id())) {
      throw new OperationDeniedException();
    }

    if (existing.getExecutedAt() != null) {
      throw new CallbackAlreadyExecutedException(id, existing.getExecutedAt());
    }

    if (request.checkNotModified(existing.getVersion().toString(), existing.getUpdatedAt().toEpochMilli())) {
      return null;
    }

    existing.setToExecuteAt(body.toExecuteAt());
    existing.setDestination(body.destination().toString());

    if (body.contentType() != null
        && body.payload() != null
        && !body.payload().isBlank()) {
      existing.setContentType(body.contentType().toString());
      existing.setPayload(Base64.getDecoder().decode(body.payload()));
    }

    service.update(existing);

    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{id}")
  ResponseEntity<Void> deleteHandler(
      @PathVariable Long id,
      @AuthorizationHeader Client client,
      WebRequest request) {

    Callback existing = service.retrieve(id);

    if (!existing.getCreatedBy().equals(client.id())) {
      throw new OperationDeniedException();
    }

    if (existing.getExecutedAt() != null) {
      throw new CallbackAlreadyExecutedException(id, existing.getExecutedAt());
    }

    if (request.checkNotModified(existing.getVersion().toString(), existing.getUpdatedAt().toEpochMilli())) {
      return null;
    }

    service.remove(existing);

    return ResponseEntity.noContent().build();
  }

}
