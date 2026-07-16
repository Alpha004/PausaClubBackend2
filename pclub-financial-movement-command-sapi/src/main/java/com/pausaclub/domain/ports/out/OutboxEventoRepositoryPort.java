package com.pausaclub.domain.ports.out;

import com.pausaclub.domain.models.OutboxEvento;

import java.util.List;
import java.util.Optional;

public interface OutboxEventoRepositoryPort {
    OutboxEvento guardar(OutboxEvento evento);
    List<OutboxEvento> buscarNoPublicados();
    Optional<OutboxEvento> buscarPorId(Long id);
    void actualizar(OutboxEvento evento);
}
