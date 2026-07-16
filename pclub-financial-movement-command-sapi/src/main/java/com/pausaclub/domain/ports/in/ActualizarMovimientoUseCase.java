package com.pausaclub.domain.ports.in;

import com.pausaclub.domain.models.FinancialMovement;

public interface ActualizarMovimientoUseCase {
    FinancialMovement actualizar(Long id, FinancialMovement movimiento);
}
