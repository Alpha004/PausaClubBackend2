package com.pausaclub.domain.ports.out;

import com.pausaclub.domain.models.OutboxEvento;

public interface OutboxEventoRepositoryPort {
    OutboxEvento guardar(OutboxEvento evento);
}
