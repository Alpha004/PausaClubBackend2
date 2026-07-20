package com.pausaclub.infra.adapters.in.mapper;

import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.domain.models.MovimientoReadPage;
import com.pausaclub.infra.adapters.in.model.MovimientoPageResponse;
import com.pausaclub.infra.adapters.in.model.MovimientoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Mapper(componentModel = "cdi")
public interface MovimientoReadResponseMapper {

    @Mapping(source = "id", target = "id", qualifiedByName = "stringToBigDecimal")
    @Mapping(source = "monto", target = "monto", qualifiedByName = "bigDecimalToDouble")
    @Mapping(source = "fechaMovimiento", target = "fechaMovimiento", qualifiedByName = "stringToLocalDate")
    MovimientoResponse toResponse(MovimientoRead domain);

    List<MovimientoResponse> toResponseList(List<MovimientoRead> domainList);

    default MovimientoPageResponse toPageResponse(MovimientoReadPage page) {
        if (page == null) {
            return null;
        }
        MovimientoPageResponse response = new MovimientoPageResponse();
        response.setContent(toResponseList(page.getContent()));
        response.setTotalElements(BigDecimal.valueOf(page.getTotalElements()));
        response.setTotalPages(page.getTotalPages());
        response.setCurrentPage(page.getCurrentPage());
        response.setSize(page.getSize());
        return response;
    }

    @Named("stringToBigDecimal")
    default BigDecimal stringToBigDecimal(String value) {
        return value != null ? new BigDecimal(value) : null;
    }

    @Named("bigDecimalToDouble")
    default Double bigDecimalToDouble(BigDecimal value) {
        return value != null ? value.doubleValue() : null;
    }

    @Named("stringToLocalDate")
    default LocalDate stringToLocalDate(String value) {
        if (value == null || value.isBlank()) return null;
        return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
    }
}
