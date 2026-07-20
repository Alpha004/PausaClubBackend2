package com.pausaclub.domain.ports.in;

import com.pausaclub.infra.adapters.in.model.ReporteDiario;
import com.pausaclub.infra.adapters.in.model.ReporteMensual;
import com.pausaclub.infra.adapters.in.model.ReporteSemanal;
import io.smallrye.mutiny.Uni;

import java.time.LocalDate;

public interface GenerarReporteUseCase {

    Uni<ReporteDiario> diario(LocalDate fecha);

    Uni<ReporteSemanal> semanal(int anio, int semana);

    Uni<ReporteMensual> mensual(int anio, int mes);
}
