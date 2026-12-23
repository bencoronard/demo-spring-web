package dev.hireben.spring.web.demo.callback.dto;

import java.net.URI;
import java.time.Instant;

import org.springframework.http.MediaType;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CallbackDTO(
    Long id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    @NotNull @Future Instant toExecuteAt,
    Instant executedAt,
    @NotNull URI destination,
    MediaType contentType,
    @Size(max = 1_398_104) String payload) {
}
