package com.pausaclub.application.usecases;

import com.pausaclub.domain.ports.in.AnularMovimientoUseCase;
import com.pausaclub.domain.ports.out.MovimientoFinancieroRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class AnularMovimientoUseCaseImpl implements AnularMovimientoUseCase {

    private final MovimientoFinancieroRepositoryPort repositoryPort;

    @Override
    public void anular(Long id) {
        repositoryPort.anular(id);
    }
}
