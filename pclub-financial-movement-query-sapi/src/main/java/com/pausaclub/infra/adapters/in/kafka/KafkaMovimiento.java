package com.pausaclub.infra.adapters.in.kafka;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KafkaMovimiento {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("tipoMovimiento")
    private String tipoMovimiento;

    @JsonProperty("categoria")
    private String categoria;

    @JsonProperty("monto")
    private BigDecimal monto;

    @JsonProperty("descripcion")
    private String descripcion;

    @JsonProperty("fechaMovimiento")
    private String fechaMovimiento;

    @JsonProperty("estado")
    private String estado;

    @JsonProperty("agregadoId")
    private String agregadoId;
}
