package com.pausaclub.application.usecases;

import com.pausaclub.domain.exceptions.MovimientoFinancieroNotFound;
import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.domain.ports.in.ObtenerMovimientoUseCase;
import com.pausaclub.domain.ports.out.MovimientoFinancieroRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class ObtenerMovimientoUseCaseImpl implements ObtenerMovimientoUseCase {

    private final MovimientoFinancieroRepositoryPort repositoryPort;

    @Override
    public FinancialMovement obtenerPorId(Long id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new MovimientoFinancieroNotFound("Movimiento Financiero no encontrado con el id: " + id));
    }
}
