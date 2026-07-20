package com.pausaclub.application.services;

import com.pausaclub.domain.ports.in.GenerarReporteUseCase;
import com.pausaclub.infra.adapters.in.model.ReporteDiario;
import com.pausaclub.infra.adapters.in.model.ReporteMensual;
import com.pausaclub.infra.adapters.in.model.ReporteSemanal;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@ApplicationScoped
@RequiredArgsConstructor
public class ReporteReadService {

    private final GenerarReporteUseCase generarReporteUseCase;

    public Uni<ReporteDiario> diario(LocalDate fecha) {
        return generarReporteUseCase.diario(fecha);
    }

    public Uni<ReporteSemanal> semanal(int anio, int semana) {
        return generarReporteUseCase.semanal(anio, semana);
    }

    public Uni<ReporteMensual> mensual(int anio, int mes) {
        return generarReporteUseCase.mensual(anio, mes);
    }
}
