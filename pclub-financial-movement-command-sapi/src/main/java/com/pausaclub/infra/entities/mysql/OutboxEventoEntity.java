package com.pausaclub.infra.entities.mysql;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "outbox_evento")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEventoEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private Long id;

    @Column(name = "agregado", nullable = false, length = 80)
    private String agregado;

    @Column(name = "agregado_id", nullable = false, length = 36)
    private String agregadoId;

    @Column(name = "tipo_evento", nullable = false, length = 80)
    private String tipoEvento;

    @Column(name = "payload", nullable = false, columnDefinition = "JSON")
    private String payload;

    @Column(name = "publicado", nullable = false)
    private Boolean publicado;

    @Column(name = "intentos", nullable = false)
    private Integer intentos;

    @Column(name = "error_publicacion", columnDefinition = "TEXT")
    private String errorPublicacion;

    @Column(name = "fecha_publicacion")
    private LocalDateTime fechaPublicacion;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

}
