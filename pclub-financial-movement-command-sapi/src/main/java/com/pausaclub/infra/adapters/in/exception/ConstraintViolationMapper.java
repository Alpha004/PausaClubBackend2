package com.pausaclub.infra.adapters.in.exception;

import com.pausaclub.infra.adapters.in.model.ErrorResponse;
import io.opentelemetry.api.trace.Span;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.OffsetDateTime;

@Provider
public class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String traceId = Span.current().getSpanContext().getTraceId();
        String mensaje = exception.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("Error de validación");

        ErrorResponse error = new ErrorResponse();
        error.setStatus(String.valueOf(400));
        error.setMensaje(mensaje);
        error.setFechaHora(OffsetDateTime.now());
        error.setTraceId(traceId);
        return Response.status(400).entity(error).build();
    }
}
