package com.pausaclub.infra.entities.cosmosdb;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoReadEntity {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("categoria")
    private String categoria;

    private String tipoMovimiento;
    private BigDecimal monto;
    private String descripcion;
    private LocalDate fechaMovimiento;
    private String estado;
    private String agregadoId;
    private String tipoEvento;
    private LocalDateTime fechaCreacion;

}
