package com.pausaclub.infra.adapters.out.cosmos.mapper;

import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.infra.adapters.in.model.EstadoMovimiento;
import com.pausaclub.infra.adapters.in.model.TipoMovimiento;
import com.pausaclub.infra.entities.cosmosdb.MovimientoReadEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(componentModel = "cdi")
public interface MovimientoReadMapper {

    @Named("stringToTipoMovimiento")
    default TipoMovimiento stringToTipoMovimiento(String value) {
        return value != null ? TipoMovimiento.fromString(value) : null;
    }

    @Named("stringToEstadoMovimiento")
    default EstadoMovimiento stringToEstadoMovimiento(String value) {
        return value != null ? EstadoMovimiento.fromString(value) : null;
    }

    @Named("tipoMovimientoToString")
    default String tipoMovimientoToString(TipoMovimiento value) {
        return value != null ? value.value() : null;
    }

    @Named("estadoMovimientoToString")
    default String estadoMovimientoToString(EstadoMovimiento value) {
        return value != null ? value.value() : null;
    }

    @org.mapstruct.Mapping(source = "tipoMovimiento", target = "tipoMovimiento", qualifiedByName = "stringToTipoMovimiento")
    @org.mapstruct.Mapping(source = "estado", target = "estado", qualifiedByName = "stringToEstadoMovimiento")
    MovimientoRead toDomain(MovimientoReadEntity entity);

    @org.mapstruct.Mapping(source = "tipoMovimiento", target = "tipoMovimiento", qualifiedByName = "tipoMovimientoToString")
    @org.mapstruct.Mapping(source = "estado", target = "estado", qualifiedByName = "estadoMovimientoToString")
    MovimientoReadEntity toEntity(MovimientoRead domain);
}
