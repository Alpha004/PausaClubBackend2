package com.pausaclub.application.services;

import com.pausaclub.domain.ports.in.GenerarReporteUseCase;
import com.pausaclub.infra.adapters.in.model.ReporteDiario;
import com.pausaclub.infra.adapters.in.model.ReporteMensual;
import com.pausaclub.infra.adapters.in.model.ReporteSemanal;
import com.pausaclub.infra.adapters.out.redis.RedisCacheRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;

import static com.pausaclub.shared.constants.Constants.*;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class ReporteCacheService {



    private final GenerarReporteUseCase generarReporteUseCase;
    private final RedisCacheRepository redisCacheRepository;

    public Uni<ReporteDiario> diario(LocalDate fecha) {
        String key = PREFIJO_DIARIO + fecha;
        int ttl = TTL_DIARIO_MINUTOS * 60;

        return redisCacheRepository.obtener(key, ReporteDiario.class)
                .onItem().transformToUni(cached -> {
                    if (cached != null) {
                        log.info("Cache HIT - Reporte diario para fecha: {}", fecha);
                        return Uni.createFrom().item(cached);
                    }
                    log.info("Cache MISS - Generando reporte diario para fecha: {}", fecha);
                    return generarReporteUseCase.diario(fecha)
                            .onItem().call(reporte -> {
                                log.info("Guardando reporte diario en cache para fecha: {}", fecha);
                                return redisCacheRepository.guardar(key, reporte, ttl);
                            });
                });
    }

    public Uni<ReporteSemanal> semanal(int anio, int semana) {
        String key = PREFIJO_SEMANAL + anio + ":" + semana;

        return redisCacheRepository.obtener(key, ReporteSemanal.class)
                .onItem().transformToUni(cached -> {
                    if (cached != null) {
                        log.info("Cache HIT - Reporte semanal para anio: {} semana: {}", anio, semana);
                        return Uni.createFrom().item(cached);
                    }
                    log.info("Cache MISS - Generando reporte semanal para anio: {} semana: {}", anio, semana);
                    return generarReporteUseCase.semanal(anio, semana)
                            .onItem().call(reporte -> {
                                log.info("Guardando reporte semanal en cache para anio: {} semana: {}", anio, semana);
                                return redisCacheRepository.guardar(key, reporte, TTL_SEMANAL_SEGUNDOS);
                            });
                });
    }

    public Uni<ReporteMensual> mensual(int anio, int mes) {
        String key = PREFIJO_MENSUAL + anio + ":" + mes;

        return redisCacheRepository.obtener(key, ReporteMensual.class)
                .onItem().transformToUni(cached -> {
                    if (cached != null) {
                        log.info("Cache HIT - Reporte mensual para anio: {} mes: {}", anio, mes);
                        return Uni.createFrom().item(cached);
                    }
                    log.info("Cache MISS - Generando reporte mensual para anio: {} mes: {}", anio, mes);
                    return generarReporteUseCase.mensual(anio, mes)
                            .onItem().call(reporte -> {
                                log.info("Guardando reporte mensual en cache para anio: {} mes: {}", anio, mes);
                                return redisCacheRepository.guardar(key, reporte, TTL_MENSUAL_SEGUNDOS);
                            });
                });
    }
}
