package com.pausaclub.application.services;

import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.domain.ports.in.ActualizarMovimientoUseCase;
import com.pausaclub.domain.ports.in.AnularMovimientoUseCase;
import com.pausaclub.domain.ports.in.RegistrarMovimientoUseCase;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class MovimientoFinancieroService {

    private final ActualizarMovimientoUseCase actualizarMovimientoUseCase;
    private final AnularMovimientoUseCase anularMovimientoUseCase;
    private final RegistrarMovimientoUseCase registrarMovimientoUseCase;

    public FinancialMovement registrar(FinancialMovement movimiento) {
        log.info("Registrando movimiento financiero");
        return registrarMovimientoUseCase.registrar(movimiento);
    }

    public FinancialMovement actualizar(Long id, FinancialMovement movimiento) {
        log.info("Actualizando movimiento financiero con id: {}", id);
        return actualizarMovimientoUseCase.actualizar(id, movimiento);
    }

    public void anular(Long id) {
        log.info("Anulando movimiento financiero con id: {}", id);
        anularMovimientoUseCase.anular(id);
    }
}
