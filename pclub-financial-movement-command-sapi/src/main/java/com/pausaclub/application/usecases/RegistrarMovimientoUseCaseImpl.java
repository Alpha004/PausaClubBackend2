package com.pausaclub.application.usecases;

import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.domain.ports.in.RegistrarMovimientoUseCase;
import com.pausaclub.domain.ports.out.MovimientoFinancieroRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class RegistrarMovimientoUseCaseImpl implements RegistrarMovimientoUseCase {

    private final MovimientoFinancieroRepositoryPort repositoryPort;

    @Override
    public FinancialMovement registrar(FinancialMovement movimiento) {
        return repositoryPort.guardar(movimiento);
    }
}
