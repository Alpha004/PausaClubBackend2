package com.pausaclub.domain.ports.out;

import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.infra.adapters.in.model.ResumenMontos;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;

import java.time.LocalDate;

public interface MovimientoReadPort {

    Uni<MovimientoRead> obtenerPorId(Long id);

    Multi<MovimientoRead> listar(String tipoMovimiento, String categoria,
                                  String estado, int offset, int size);

    Uni<Long> contar(String tipoMovimiento, String categoria, String estado);

    Uni<ResumenMontos> obtenerResumen(LocalDate fechaInicio, LocalDate fechaFin,
                                 String tipoMovimiento);
}
