package com.pausaclub.infra.adapters.out.repositories;

import com.pausaclub.infra.entities.mysql.OutboxEventoEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OutboxEventoRepository implements PanacheRepository<OutboxEventoEntity> {
}
