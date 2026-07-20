package com.pausaclub.infra.adapters.in.kafka;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KafkaEvent {

    @JsonProperty("tipoEvento")
    private String tipoEvento;

    @JsonProperty("fechaCreacion")
    private String fechaCreacion;

    @JsonProperty("agregado")
    private String agregado;

    @JsonProperty("agregadoId")
    private String agregadoId;

    @JsonProperty("movimiento")
    private KafkaMovimiento movimiento;
}
