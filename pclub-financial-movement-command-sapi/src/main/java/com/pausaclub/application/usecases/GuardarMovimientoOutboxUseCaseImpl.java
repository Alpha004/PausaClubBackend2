package com.pausaclub.application.usecases;

import com.pausaclub.domain.models.OutboxEvento;
import com.pausaclub.domain.ports.in.GuardarMovimientoOutboxUseCase;
import com.pausaclub.domain.ports.out.OutboxEventoRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class GuardarMovimientoOutboxUseCaseImpl implements GuardarMovimientoOutboxUseCase {

    private final OutboxEventoRepositoryPort outboxEventoRepositoryPort;

    @Override
    public OutboxEvento guardar(OutboxEvento evento) {
        return this.outboxEventoRepositoryPort.guardar(evento);
    }
}
