package com.pausaclub.infra.adapters.in.controllers;

import com.pausaclub.application.services.ReporteCacheService;
import com.pausaclub.infra.adapters.in.model.ReporteDiario;
import com.pausaclub.infra.adapters.in.model.ReporteMensual;
import com.pausaclub.infra.adapters.in.model.ReporteSemanal;
import com.pausaclub.infra.adapters.in.resources.ReportesResource;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@ApplicationScoped
@RequiredArgsConstructor
public class ReporteReadController implements ReportesResource {

    private final ReporteCacheService reporteCacheService;

    @Override
    public Uni<ReporteDiario> reporteDiario(LocalDate fecha) {
        return reporteCacheService.diario(fecha);
    }

    @Override
    public Uni<ReporteSemanal> reporteSemanal(Integer anio, Integer semana) {
        return reporteCacheService.semanal(anio, semana);
    }

    @Override
    public Uni<ReporteMensual> reporteMensual(Integer anio, Integer mes) {
        return reporteCacheService.mensual(anio, mes);
    }
}
