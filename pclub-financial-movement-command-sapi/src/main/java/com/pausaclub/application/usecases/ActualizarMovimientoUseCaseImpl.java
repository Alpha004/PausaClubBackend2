package com.pausaclub.application.usecases;

import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.domain.ports.in.ActualizarMovimientoUseCase;
import com.pausaclub.domain.ports.out.MovimientoFinancieroRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class ActualizarMovimientoUseCaseImpl implements ActualizarMovimientoUseCase {

    private final MovimientoFinancieroRepositoryPort repositoryPort;

    @Override
    public FinancialMovement actualizar(Long id, FinancialMovement movimiento) {
        return repositoryPort.actualizarPorId(id,movimiento);
    }
}
