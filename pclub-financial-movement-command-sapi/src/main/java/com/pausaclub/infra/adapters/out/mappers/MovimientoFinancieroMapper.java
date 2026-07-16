package com.pausaclub.infra.adapters.out.mappers;

import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.infra.entities.mysql.MovimientoFinancieroEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "cdi")
public interface MovimientoFinancieroMapper {

    @Mapping(source = "versionRegistro", target = "versionMovimiento")
    FinancialMovement toDomain(MovimientoFinancieroEntity entity);

    @Mapping(source = "versionMovimiento", target = "versionRegistro")
    MovimientoFinancieroEntity toEntity(FinancialMovement domain);
}
