package com.pausaclub.infra.adapters.out.repositories;

import com.pausaclub.domain.models.OutboxEvento;
import com.pausaclub.domain.ports.out.OutboxEventoRepositoryPort;
import com.pausaclub.infra.adapters.out.mappers.OutboxEventoMapper;
import com.pausaclub.infra.entities.mysql.OutboxEventoEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class OutboxEventoAdapter implements OutboxEventoRepositoryPort {

    private final OutboxEventoRepository outboxEventoRepository;
    private final OutboxEventoMapper outboxEventoMapper;

    @Override
    @Transactional
    public OutboxEvento guardar(OutboxEvento evento) {
        OutboxEventoEntity entity = outboxEventoMapper.toEntity(evento);
        outboxEventoRepository.persist(entity);
        return outboxEventoMapper.toDomain(entity);
    }
}
