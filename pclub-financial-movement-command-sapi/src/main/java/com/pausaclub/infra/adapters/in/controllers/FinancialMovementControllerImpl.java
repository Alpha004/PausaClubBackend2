package com.pausaclub.infra.adapters.in.controllers;

import com.pausaclub.application.services.MovimientoFinancieroService;
import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.infra.adapters.in.mappers.MovimientoRequestMapper;
import com.pausaclub.infra.adapters.in.mappers.MovimientoResponseMapper;
import com.pausaclub.infra.adapters.in.model.MovimientoRequest;
import com.pausaclub.infra.adapters.in.model.MovimientoResponse;
import com.pausaclub.infra.adapters.in.resources.MovimientosResource;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Path("/api/v1/movimientos")
@Slf4j
public class FinancialMovementControllerImpl implements MovimientosResource {

    @Inject
    MovimientoFinancieroService movimientoFinancieroService;

    @Inject
    MovimientoRequestMapper requestMapper;

    @Inject
    MovimientoResponseMapper responseMapper;

    @Override
    public MovimientoResponse actualizarMovimiento(BigDecimal id, MovimientoRequest movimientoRequest) {
        log.info("PUT /api/v1/movimientos/{} - Actualizando movimiento financiero", id);
        FinancialMovement domain = requestMapper.toDomain(movimientoRequest);
        FinancialMovement actualizado = movimientoFinancieroService.actualizar(id.longValue(), domain);
        return responseMapper.toResponse(actualizado);
    }

    @Override
    public Response anularMovimiento(BigDecimal id) {
        log.info("DELETE /api/v1/movimientos/{} - Anulando movimiento financiero", id);
        movimientoFinancieroService.anular(id.longValue());
        return Response.noContent().build();
    }

    @Override
    public MovimientoResponse registrarMovimiento(MovimientoRequest movimientoRequest) {
        log.info("POST /api/v1/movimientos - Registrando movimiento financiero");
        FinancialMovement domain = requestMapper.toDomain(movimientoRequest);
        FinancialMovement registrado = movimientoFinancieroService.registrar(domain);
        return responseMapper.toResponse(registrado);
    }
}