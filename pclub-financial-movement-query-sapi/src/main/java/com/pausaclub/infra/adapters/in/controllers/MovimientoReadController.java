package com.pausaclub.infra.adapters.in.controllers;

import com.pausaclub.application.services.MovimientoReadService;
import com.pausaclub.infra.adapters.in.mapper.MovimientoReadResponseMapper;
import com.pausaclub.infra.adapters.in.model.EstadoMovimiento;
import com.pausaclub.infra.adapters.in.model.MovimientoPageResponse;
import com.pausaclub.infra.adapters.in.model.MovimientoResponse;
import com.pausaclub.infra.adapters.in.model.TipoMovimiento;
import com.pausaclub.infra.adapters.in.resources.MovimientosResource;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Path;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;


@ApplicationScoped
@RequiredArgsConstructor
public class MovimientoReadController implements MovimientosResource {

    private final MovimientoReadService movimientoReadService;
    private final MovimientoReadResponseMapper responseMapper;

    @Override
    public Uni<MovimientoPageResponse> listarMovimientos(
            TipoMovimiento tipoMovimiento,
            String categoria,
            EstadoMovimiento estado,
            Integer page,
            Integer size) {
        return movimientoReadService.listar(
                tipoMovimiento != null ? tipoMovimiento.name() : null,
                categoria,
                estado != null ? estado.name() : null,
                page != null ? page : 0,
                size != null ? size : 20
        ).onItem().transform(responseMapper::toPageResponse);
    }

    @Override
    public Uni<MovimientoResponse> obtenerMovimientoPorId(BigDecimal id) {
        return movimientoReadService.obtener(id.longValue())
                .onItem().transform(responseMapper::toResponse);
    }
}
