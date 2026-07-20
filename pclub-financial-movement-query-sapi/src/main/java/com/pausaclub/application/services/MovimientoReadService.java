package com.pausaclub.application.services;

import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.domain.models.MovimientoReadPage;
import com.pausaclub.domain.ports.in.ListarMovimientosUseCase;
import com.pausaclub.domain.ports.in.ObtenerMovimientoUseCase;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class MovimientoReadService {

    private final ListarMovimientosUseCase listarMovimientosUseCase;
    private final ObtenerMovimientoUseCase obtenerMovimientoUseCase;

    public Uni<MovimientoReadPage> listar(String tipoMovimiento, String categoria,
                                          String estado, int page, int size) {
        return listarMovimientosUseCase.listar(tipoMovimiento, categoria, estado, page, size);
    }

    public Uni<MovimientoRead> obtener(Long id) {
        return obtenerMovimientoUseCase.obtener(id);
    }
}
