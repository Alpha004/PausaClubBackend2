package com.pausaclub.infra.adapters.in.kafka.mapper;

import com.pausaclub.infra.adapters.in.kafka.KafkaEvent;
import com.pausaclub.infra.entities.cosmosdb.MovimientoReadEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "cdi")
public interface KafkaEventMapper {

    @Mapping(source = "movimiento.id", target = "id")
    @Mapping(source = "movimiento.tipoMovimiento", target = "tipoMovimiento")
    @Mapping(source = "movimiento.categoria", target = "categoria")
    @Mapping(source = "movimiento.monto", target = "monto")
    @Mapping(source = "movimiento.descripcion", target = "descripcion")
    @Mapping(source = "movimiento.fechaMovimiento", target = "fechaMovimiento")
    @Mapping(source = "movimiento.estado", target = "estado")
    @Mapping(source = "movimiento.agregadoId", target = "agregadoId")
    @Mapping(source = "tipoEvento", target = "tipoEvento")
    @Mapping(source = "fechaCreacion", target = "fechaCreacion")
    MovimientoReadEntity toEntity(KafkaEvent event);
}
