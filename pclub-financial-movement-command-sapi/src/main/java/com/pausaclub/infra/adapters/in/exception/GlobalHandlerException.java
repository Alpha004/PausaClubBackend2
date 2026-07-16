package com.pausaclub.infra.adapters.in.exception;

import com.pausaclub.domain.exceptions.MovimientoFinancieroAlreadyAnulado;
import com.pausaclub.domain.exceptions.MovimientoFinancieroNotFound;
import com.pausaclub.infra.adapters.in.model.ErrorResponse;
import io.opentelemetry.api.trace.Span;
import io.vertx.core.http.HttpServerRequest;
import jakarta.inject.Inject;
import jakarta.json.bind.JsonbException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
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
        Response errorResponse = mapException(exception);
        return errorResponse;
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
            case WebApplicationException webAppEx -> {
                int status = webAppEx.getResponse().getStatus();
                yield buildErrorResponse(status, exception.getMessage(), traceId);
            }
            case IllegalArgumentException ex ->
                    buildErrorResponse(400, ex.getMessage(), traceId);
            case JsonbException ex ->
                    buildErrorResponse(400, ex.getMessage(), traceId);
            case MovimientoFinancieroNotFound ex ->
                    buildErrorResponse(404, ex.getMessage(), traceId);
            case MovimientoFinancieroAlreadyAnulado ex ->
                    buildErrorResponse(409, ex.getMessage(), traceId);
            case ConstraintViolationException ex -> {
                String mensaje = ex.getConstraintViolations().stream()
                        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                        .reduce((a, b) -> a + "\n" + b)
                        .orElse("Error de validación");
                yield buildErrorResponse(400, mensaje, traceId);
            }
            default -> {
                log.error("Fallo en procesar la request: {}", request.absoluteURI());
                yield buildErrorResponse(500, "Internal Server Error", traceId);
            }
        };
    }
}
