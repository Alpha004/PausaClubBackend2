package com.pausaclub.domain.ports.in;

import com.pausaclub.domain.models.MovimientoRead;
import io.smallrye.mutiny.Uni;

public interface ObtenerMovimientoUseCase {

    Uni<MovimientoRead> obtener(Long id);
}
