package com.pausaclub.infra.adapters.in.mappers;

import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.infra.adapters.in.model.MovimientoRequest;
import com.pausaclub.infra.adapters.in.model.MovimientoResponse;
import com.pausaclub.infra.adapters.in.model.TipoMovimiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;

@Mapper(componentModel = "cdi")
public interface MovimientoRequestMapper {

    @Mapping(source = "monto", target = "monto", qualifiedByName = "doubleToBigDecimal")
    FinancialMovement toDomain(MovimientoRequest request);

    @Named("doubleToBigDecimal")
    default BigDecimal doubleToBigDecimal(Double value) {
        return value != null ? BigDecimal.valueOf(value) : null;
    }

    @Named("bigDecimalToDouble")
    default Double bigDecimalToDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : null;
    }
}
