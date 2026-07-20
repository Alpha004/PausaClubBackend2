package com.pausaclub.domain.models;

import com.pausaclub.infra.adapters.in.model.EstadoMovimiento;
import com.pausaclub.infra.adapters.in.model.TipoMovimiento;
import lombok.*;

import java.math.BigDecimal;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MovimientoRead {

    private String id;
    private String categoria;
    private TipoMovimiento tipoMovimiento;
    private BigDecimal monto;
    private String descripcion;
    private String fechaMovimiento;
    private EstadoMovimiento estado;
    private String agregadoId;
    private String tipoEvento;
    private String fechaCreacion;
}
