package com.pausaclub.infra.adapters.in.exception;

import com.pausaclub.infra.adapters.in.model.ErrorResponse;
import io.opentelemetry.api.trace.Span;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.OffsetDateTime;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException exception) {
        String traceId = Span.current().getSpanContext().getTraceId();

        ErrorResponse error = new ErrorResponse();
        error.setStatus(String.valueOf(exception.getResponse().getStatus()));
        error.setMensaje(exception.getMessage());
        error.setFechaHora(OffsetDateTime.now());
        error.setTraceId(traceId);
        return Response.status(exception.getResponse().getStatus()).entity(error).build();
    }
}
