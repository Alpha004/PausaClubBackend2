package com.pausaclub.domain.ports.in;

import com.pausaclub.domain.models.FinancialMovement;

public interface ObtenerMovimientoUseCase {
    FinancialMovement obtenerPorId(Long id);
}
