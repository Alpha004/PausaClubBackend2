package com.pausaclub.shared.constants;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.quarkus.runtime.annotations.RegisterForReflection;

public final class Constants {
    public static final int TTL_DIARIO_MINUTOS = 10;
    public static final int TTL_SEMANAL_SEGUNDOS = 86400;
    public static final int TTL_MENSUAL_SEGUNDOS = 86400;

    public static final String PREFIJO_DIARIO = "reporte:diario:";
    public static final String PREFIJO_SEMANAL = "reporte:semanal:";
    public static final String PREFIJO_MENSUAL = "reporte:mensual:";

    public static final String VAULT_PATH = "pclub/cosmosdb";

    public static final String COSMOS_DATABASE = "pclub-report-database";
    public static final String COSMOS_CONTAINER = "movimiento-reporte";

    @RegisterForReflection
    public record CosmosCountResult(@JsonProperty("$1") long value) {}
}
