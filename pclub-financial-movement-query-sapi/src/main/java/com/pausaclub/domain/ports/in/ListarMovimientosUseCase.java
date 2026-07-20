package com.pausaclub.domain.ports.in;

import com.pausaclub.domain.models.MovimientoReadPage;
import io.smallrye.mutiny.Uni;

public interface ListarMovimientosUseCase {

    Uni<MovimientoReadPage> listar(String tipoMovimiento, String categoria,
                          String estado, int page, int size);
}
