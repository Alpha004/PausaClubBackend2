package com.pausaclub.domain.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutboxEvento {
    private Long id;
    private String agregado;
    private String agregadoId;
    private String tipoEvento;
    private String payload;
    private Boolean publicado;
    private Integer intentos;
    private String errorPublicacion;
    private LocalDateTime fechaPublicacion;
    private LocalDateTime fechaCreacion;
}
