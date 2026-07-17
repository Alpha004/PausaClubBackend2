package com.pausaclub.domain.ports.in;

import com.pausaclub.domain.models.OutboxEvento;

public interface GuardarMovimientoOutboxUseCase {
    OutboxEvento guardar(OutboxEvento evento);
}
