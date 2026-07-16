package com.pausaclub.infra.entities.mysql;

import com.pausaclub.infra.adapters.in.model.EstadoMovimiento;
import com.pausaclub.infra.adapters.in.model.TipoMovimiento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento_financiero")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MovimientoFinancieroEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipo_movimiento")
    @Enumerated(EnumType.STRING)
    private TipoMovimiento tipoMovimiento;

    @Column(name = "categoria", length = 100)
    private String categoria;

    @Column(name = "monto", precision = 12,scale = 2)
    private BigDecimal monto;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "fecha_movimiento")
    private LocalDate fechaMovimiento;

    @Column(name = "estado")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EstadoMovimiento estado = EstadoMovimiento.ACTIVO;

    @Column(name = "usuario_creacion", length = 60)
    private String usuarioCreacion;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "usuario_actualizacion", length = 60)
    private String usuarioActualizacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "usuario_anulacion", length = 60)
    private String usuarioAnulacion;

    @Column(name = "fecha_anulacion")
    private LocalDateTime fechaAnulacion;

    @Version
    @Column(name = "version_registro")
    private Long versionRegistro;

}
