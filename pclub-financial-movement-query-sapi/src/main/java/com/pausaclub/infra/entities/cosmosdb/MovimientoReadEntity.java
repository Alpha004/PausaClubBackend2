package com.pausaclub.infra.entities.cosmosdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.quarkus.runtime.annotations.RegisterForReflection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@RegisterForReflection
public class MovimientoReadEntity {

    @JsonProperty("id")
    private String id;

    @JsonProperty("categoria")
    private String categoria;

    private String tipoMovimiento;
    private BigDecimal monto;
    private String descripcion;

    @JsonDeserialize(using = FlexibleDateDeserializer.class)
    private String fechaMovimiento;

    private String estado;
    private String agregadoId;
    private String tipoEvento;

    @JsonDeserialize(using = FlexibleDateDeserializer.class)
    private String fechaCreacion;

}
