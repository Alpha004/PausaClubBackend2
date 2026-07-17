package com.pausaclub.application.services;

import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.domain.models.OutboxEvento;
import com.pausaclub.domain.ports.in.ActualizarMovimientoUseCase;
import com.pausaclub.domain.ports.in.AnularMovimientoUseCase;
import com.pausaclub.domain.ports.in.GuardarMovimientoOutboxUseCase;
import com.pausaclub.domain.ports.in.ObtenerMovimientoUseCase;
import com.pausaclub.domain.ports.in.RegistrarMovimientoUseCase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class MovimientoFinancieroService {

    private final ActualizarMovimientoUseCase actualizarMovimientoUseCase;
    private final AnularMovimientoUseCase anularMovimientoUseCase;
    private final RegistrarMovimientoUseCase registrarMovimientoUseCase;
    private final ObtenerMovimientoUseCase obtenerMovimientoUseCase;
    private final GuardarMovimientoOutboxUseCase guardarMovimientoOutboxUseCase;

    @Transactional
    public FinancialMovement registrar(FinancialMovement movimiento) {
        log.info("Registrando movimiento financiero");
        FinancialMovement resultado = registrarMovimientoUseCase.registrar(movimiento);
        publicarEvento("MovimientoFinancieroCreado", resultado);
        return resultado;
    }

    @Transactional
    public FinancialMovement actualizar(Long id, FinancialMovement movimiento) {
        log.info("Actualizando movimiento financiero con id: {}", id);
        FinancialMovement resultado = actualizarMovimientoUseCase.actualizar(id, movimiento);
        publicarEvento("MovimientoFinancieroActualizado", resultado);
        return resultado;
    }

    @Transactional
    public void anular(Long id) {
        log.info("Anulando movimiento financiero con id: {}", id);
        anularMovimientoUseCase.anular(id);
        FinancialMovement resultado = obtenerMovimientoUseCase.obtenerPorId(id);
        publicarEvento("MovimientoFinancieroAnulado", resultado);
    }

    private void publicarEvento(String tipoEvento, FinancialMovement movimiento) {
        LocalDateTime ahora = LocalDateTime.now();
        OutboxEvento evento = OutboxEvento.builder()
                .agregado("MovimientoFinanciero")
                .agregadoId(movimiento.getId().toString())
                .tipoEvento(tipoEvento)
                .payload(toJson(tipoEvento, ahora, movimiento))
                .fechaCreacion(ahora)
                .build();
        guardarMovimientoOutboxUseCase.guardar(evento);
        log.info("Evento outbox publicado: {} para movimiento {}", tipoEvento, movimiento.getId());
    }

    private String toJson(String tipoEvento, LocalDateTime fechaCreacion, FinancialMovement movimiento) {
        return """
                {
                    "tipoEvento": "%s",
                    "fechaCreacion": "%s",
                    "agregado": "MovimientoFinanciero",
                    "agregadoId": "%s",
                    "movimiento": {
                        "id": %s,
                        "tipoMovimiento": "%s",
                        "categoria": "%s",
                        "monto": %s,
                        "descripcion": "%s",
                        "fechaMovimiento": "%s",
                        "estado": "%s",
                        "agregadoId": "%s"
                    }
                }
                """.formatted(
                tipoEvento,
                fechaCreacion,
                movimiento.getId(),
                movimiento.getId(),
                movimiento.getTipoMovimiento(),
                movimiento.getCategoria(),
                movimiento.getMonto(),
                movimiento.getDescripcion(),
                movimiento.getFechaMovimiento(),
                movimiento.getEstado(),
                movimiento.getId()
        );
    }
}
