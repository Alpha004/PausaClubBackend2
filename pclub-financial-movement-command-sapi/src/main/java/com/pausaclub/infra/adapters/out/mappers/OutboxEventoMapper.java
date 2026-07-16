package com.pausaclub.infra.adapters.out.mappers;

import com.pausaclub.domain.models.OutboxEvento;
import com.pausaclub.infra.entities.mysql.OutboxEventoEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "cdi")
public interface OutboxEventoMapper {

    OutboxEvento toDomain(OutboxEventoEntity entity);

    OutboxEventoEntity toEntity(OutboxEvento domain);
}
