package com.pausaclub.infra.adapters.in.mappers;

import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.infra.adapters.in.model.Auditoria;
import com.pausaclub.infra.adapters.in.model.EstadoMovimiento;
import com.pausaclub.infra.adapters.in.model.MovimientoResponse;
import com.pausaclub.infra.adapters.in.model.TipoMovimiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "cdi")
public interface MovimientoResponseMapper {

    @Mapping(source = "monto", target = "monto", qualifiedByName = "bigDecimalToDouble")
    @Mapping(source = "estado", target = "estado", qualifiedByName = "stringToEstadoMovimiento")
    @Mapping(target = "auditoria", expression = "java(buildAuditoria(financialMovement))")
    MovimientoResponse toResponse(FinancialMovement financialMovement);

    @Named("stringToTipoMovimiento")
    default TipoMovimiento stringToTipoMovimiento(String value) {
        return value != null ? TipoMovimiento.fromString(value) : null;
    }

    @Named("stringToEstadoMovimiento")
    default EstadoMovimiento stringToEstadoMovimiento(String value) {
        return value != null ? EstadoMovimiento.fromString(value) : null;
    }

    default Auditoria buildAuditoria(FinancialMovement financialMovement) {
        if (financialMovement == null) {
            return null;
        }
        Auditoria auditoria = new Auditoria();
        auditoria.setUsuarioCreacion(financialMovement.getUsuarioCreacion());
        auditoria.setFechaCreacion(toOffsetDateTime(financialMovement.getFechaCreacion()));
        auditoria.setUsuarioActualizacion(financialMovement.getUsuarioActualizacion());
        auditoria.setFechaActualizacion(toOffsetDateTime(financialMovement.getFechaActualizacion()));
        return auditoria;
    }

    @Named("bigDecimalToDouble")
    default Double bigDecimalToDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : null;
    }

    default OffsetDateTime toOffsetDateTime(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atOffset(ZoneOffset.UTC) : null;
    }
}
