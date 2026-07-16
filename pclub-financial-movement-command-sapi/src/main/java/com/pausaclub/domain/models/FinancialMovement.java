package com.pausaclub.domain.models;

import com.pausaclub.infra.adapters.in.model.TipoMovimiento;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FinancialMovement {
    private Long id;
    private TipoMovimiento tipoMovimiento;
    private String categoria;
    private BigDecimal monto;
    private String descripcion;
    private LocalDate fechaMovimiento;
    private String estado;
    private Long versionMovimiento;
    private String usuarioCreacion;
    private LocalDateTime fechaCreacion;
    private String usuarioActualizacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioAnulacion;
    private LocalDateTime fechaAnulacion;
}
