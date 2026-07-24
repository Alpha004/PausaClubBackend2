package com.pausaclub.infra.adapters.in.exception;

import com.pausaclub.infra.adapters.in.model.ErrorResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.opentelemetry.api.trace.Span;
import io.vertx.core.http.HttpServerRequest;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;

@Provider
@Slf4j
public class GlobalHandlerException implements ExceptionMapper<Exception> {

    @Inject
    HttpServerRequest request;

    @Override
    public Response toResponse(Exception exception) {
        return mapException(exception);
    }

    private Response buildErrorResponse(int status, String mensaje, String traceId) {
        ErrorResponse error = new ErrorResponse();
        error.setStatus(String.valueOf(status));
        error.setMensaje(mensaje);
        error.setFechaHora(OffsetDateTime.now());
        error.setTraceId(traceId);
        return Response.status(status).entity(error).build();
    }

    private Response mapException(Exception exception) {
        String traceId = Span.current().getSpanContext().getTraceId();

        return switch (exception) {
            case IllegalArgumentException ex ->
                    buildErrorResponse(400, ex.getMessage(), traceId);
            case JsonProcessingException ex ->
                    buildErrorResponse(400, ex.getMessage(), traceId);
            case jakarta.ws.rs.NotFoundException ex ->
                    buildErrorResponse(404, ex.getMessage(), traceId);
            default -> {
                log.error("Fallo en procesar la request: {}", request.absoluteURI());
                log.error("Full stack trace:", exception);
                log.error("Error encontrado: {}", exception.getMessage());
                yield buildErrorResponse(500, exception.getMessage(), traceId);
            }
        };
    }
}
