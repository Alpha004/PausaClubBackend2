package com.pausaclub.application.usecases;

import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.domain.ports.in.ObtenerMovimientoUseCase;
import com.pausaclub.domain.ports.out.MovimientoReadPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class ObtenerMovimientoUseCaseImpl implements ObtenerMovimientoUseCase {

    private final MovimientoReadPort movimientoReadPort;

    @Override
    public Uni<MovimientoRead> obtener(Long id) {
        return movimientoReadPort.obtenerPorId(id);
    }
}
