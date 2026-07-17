package com.pausaclub.domain.ports.out;

import com.pausaclub.domain.models.FinancialMovement;

import java.util.Optional;

public interface MovimientoFinancieroRepositoryPort {
    FinancialMovement guardar(FinancialMovement movimiento);
    FinancialMovement actualizarPorId(Long id, FinancialMovement movimiento);
    Optional<FinancialMovement> findById(Long id);
    void anular(Long id);
}
