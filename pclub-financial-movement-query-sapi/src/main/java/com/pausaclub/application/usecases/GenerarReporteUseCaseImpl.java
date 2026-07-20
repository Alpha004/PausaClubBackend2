package com.pausaclub.application.usecases;

import com.pausaclub.domain.ports.in.GenerarReporteUseCase;
import com.pausaclub.domain.ports.out.MovimientoReadPort;
import com.pausaclub.infra.adapters.in.model.ReporteDiario;
import com.pausaclub.infra.adapters.in.model.ReporteMensual;
import com.pausaclub.infra.adapters.in.model.ReporteSemanal;
import com.pausaclub.infra.adapters.in.model.ResumenMontos;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;

@ApplicationScoped
@RequiredArgsConstructor
public class GenerarReporteUseCaseImpl implements GenerarReporteUseCase {

    private final MovimientoReadPort movimientoReadPort;

    @Override
    public Uni<ReporteDiario> diario(LocalDate fecha) {
        Uni<ResumenMontos> ingresos = movimientoReadPort.obtenerResumen(fecha, fecha, "INGRESO");
        Uni<ResumenMontos> egresos = movimientoReadPort.obtenerResumen(fecha, fecha, "EGRESO");

        return Uni.combine().all().unis(ingresos, egresos)
                .asTuple()
                .onItem().transform(tuple -> {
                    ResumenMontos ing = tuple.getItem1();
                    ResumenMontos egr = tuple.getItem2();

                    ReporteDiario reporte = new ReporteDiario();
                    reporte.setFecha(fecha);
                    reporte.setIngresos(ing);
                    reporte.setEgresos(egr);
                    reporte.setBalance(ing.getTotal() - egr.getTotal());
                    return reporte;
                });
    }

    @Override
    public Uni<ReporteSemanal> semanal(int anio, int semana) {
        LocalDate fechaInicio = LocalDate.of(anio, 1, 4)
                .with(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR, semana)
                .with(DayOfWeek.MONDAY);
        LocalDate fechaFin = fechaInicio.plusDays(6);

        Uni<ResumenMontos> ingresos = movimientoReadPort.obtenerResumen(fechaInicio, fechaFin, "INGRESO");
        Uni<ResumenMontos> egresos = movimientoReadPort.obtenerResumen(fechaInicio, fechaFin, "EGRESO");

        return Uni.combine().all().unis(ingresos, egresos)
                .asTuple()
                .onItem().transform(tuple -> {
                    ResumenMontos ing = tuple.getItem1();
                    ResumenMontos egr = tuple.getItem2();

                    ReporteSemanal reporte = new ReporteSemanal();
                    reporte.setSemana(anio + "-W" + String.format("%02d", semana));
                    reporte.setFechaInicio(fechaInicio);
                    reporte.setFechaFin(fechaFin);
                    reporte.setIngresos(ing);
                    reporte.setEgresos(egr);
                    reporte.setBalance(ing.getTotal() - egr.getTotal());
                    return reporte;
                });
    }

    @Override
    public Uni<ReporteMensual> mensual(int anio, int mes) {
        YearMonth yearMonth = YearMonth.of(anio, mes);
        LocalDate fechaInicio = yearMonth.atDay(1);
        LocalDate fechaFin = yearMonth.atEndOfMonth();

        Uni<ResumenMontos> ingresos = movimientoReadPort.obtenerResumen(fechaInicio, fechaFin, "INGRESO");
        Uni<ResumenMontos> egresos = movimientoReadPort.obtenerResumen(fechaInicio, fechaFin, "EGRESO");

        return Uni.combine().all().unis(ingresos, egresos)
                .asTuple()
                .onItem().transform(tuple -> {
                    ResumenMontos ing = tuple.getItem1();
                    ResumenMontos egr = tuple.getItem2();

                    ReporteMensual reporte = new ReporteMensual();
                    reporte.setMes(anio + "-" + String.format("%02d", mes));
                    reporte.setIngresos(ing);
                    reporte.setEgresos(egr);
                    reporte.setBalance(ing.getTotal() - egr.getTotal());
                    return reporte;
                });
    }
}
