package com.pausaclub.domain.ports.in;

import com.pausaclub.domain.models.FinancialMovement;

public interface RegistrarMovimientoUseCase {
    FinancialMovement registrar(FinancialMovement movimiento);
}
