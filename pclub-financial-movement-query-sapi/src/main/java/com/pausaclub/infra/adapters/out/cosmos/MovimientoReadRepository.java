package com.pausaclub.infra.adapters.out.cosmos;

import com.azure.cosmos.CosmosAsyncClient;
import com.azure.cosmos.CosmosAsyncContainer;
import com.azure.cosmos.models.CosmosQueryRequestOptions;
import com.azure.cosmos.models.SqlParameter;
import com.azure.cosmos.models.SqlQuerySpec;
import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.domain.ports.out.MovimientoReadPort;
import com.pausaclub.infra.adapters.in.model.ResumenMontos;
import com.pausaclub.infra.adapters.out.cosmos.mapper.MovimientoReadMapper;
import com.pausaclub.infra.entities.cosmosdb.MovimientoReadEntity;
import io.quarkus.vault.VaultKVSecretEngine;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import io.quarkus.runtime.StartupEvent;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.pausaclub.shared.constants.Constants.VAULT_PATH;

@ApplicationScoped
public class MovimientoReadRepository implements MovimientoReadPort {

    @Inject
    CosmosAsyncClient cosmosClient;

    @Inject
    MovimientoReadMapper movimientoReadMapper;

    @Inject
    VaultKVSecretEngine kvSecretEngine;

    private CosmosAsyncContainer container;

    void onStart(@Observes StartupEvent ev) {
        Map<String, String> secrets = kvSecretEngine.readSecret(VAULT_PATH);
        String databaseName = secrets.get("database");
        this.container = cosmosClient.getDatabase(databaseName)
                .getContainer("movimiento-reporte");
    }

    @Override
    public Uni<MovimientoRead> obtenerPorId(Long id) {
        SqlQuerySpec query = new SqlQuerySpec(
                "SELECT * FROM c WHERE c.id = @id",
                List.of(new SqlParameter("@id", String.valueOf(id)))
        );
        return Uni.createFrom().completionStage(() ->
                container.queryItems(query, new CosmosQueryRequestOptions(), MovimientoReadEntity.class)
                        .collectList()
                        .map(list -> list.stream()
                                .findFirst()
                                .map(movimientoReadMapper::toDomain)
                                .orElse(null))
                        .toFuture()
        );
    }

    @Override
    public Multi<MovimientoRead> listar(String tipoMovimiento, String categoria,
                                        String estado, int offset, int size) {
        SqlQuerySpec query = buildFilterQuery(
                "SELECT * FROM c",
                tipoMovimiento, categoria, estado
        );
        query.setQueryText(query.getQueryText()
                + " ORDER BY c.fechaMovimiento DESC"
                + " OFFSET " + offset + " LIMIT " + size);

        return Uni.createFrom().completionStage(() ->
                container.queryItems(query, new CosmosQueryRequestOptions(), MovimientoReadEntity.class)
                        .collectList()
                        .map(list -> list.stream()
                                .map(movimientoReadMapper::toDomain)
                                .toList())
                        .toFuture()
        ).onItem().transformToMulti(list -> Multi.createFrom().iterable(list));
    }

    @Override
    public Uni<Long> contar(String tipoMovimiento, String categoria, String estado) {
        SqlQuerySpec query = buildFilterQuery(
                "SELECT VALUE COUNT(1) FROM c",
                tipoMovimiento, categoria, estado
        );
        return Uni.createFrom().completionStage(() ->
                container.queryItems(query, new CosmosQueryRequestOptions(), Long.class)
                        .collectList()
                        .map(list -> list.stream()
                                .findFirst()
                                .orElse(0L))
                        .toFuture()
        );
    }

    @Override
    public Uni<ResumenMontos> obtenerResumen(LocalDate fechaInicio, LocalDate fechaFin,
                                              String tipoMovimiento) {
        SqlQuerySpec query = new SqlQuerySpec(
                "SELECT COUNT(1) AS cantidad, SUM(c.monto) AS total FROM c"
                        + " WHERE c.tipoMovimiento = @tipo"
                        + " AND c.fechaMovimiento >= @inicio AND c.fechaMovimiento <= @fin",
                List.of(
                        new SqlParameter("@tipo", tipoMovimiento),
                        new SqlParameter("@inicio", fechaInicio.toString()),
                        new SqlParameter("@fin", fechaFin.toString())
                )
        );

        return Uni.createFrom().completionStage(() ->
                container.queryItems(query, new CosmosQueryRequestOptions(), ResumenMovimiento.class)
                        .collectList()
                        .map(list -> {
                            ResumenMovimiento raw = list.stream().findFirst().orElse(null);
                            ResumenMontos rm = new ResumenMontos();
                            if (raw == null) {
                                rm.setCantidad(0);
                                rm.setTotal(0.0);
                            } else {
                                rm.setCantidad((int) raw.cantidad());
                                rm.setTotal(raw.total());
                            }
                            return rm;
                        })
                        .toFuture()
        );
    }

    private SqlQuerySpec buildFilterQuery(String selectBase, String tipoMovimiento,
                                          String categoria, String estado) {
        List<SqlParameter> params = new ArrayList<>();
        StringBuilder where = new StringBuilder();

        if (tipoMovimiento != null) {
            where.append(" AND c.tipoMovimiento = @tipo");
            params.add(new SqlParameter("@tipo", tipoMovimiento));
        }
        if (categoria != null) {
            where.append(" AND c.categoria = @categoria");
            params.add(new SqlParameter("@categoria", categoria));
        }
        if (estado != null) {
            where.append(" AND c.estado = @estado");
            params.add(new SqlParameter("@estado", estado));
        }

        String sql = selectBase + " WHERE 1=1" + where;
        return new SqlQuerySpec(sql, params);
    }

    public Uni<MovimientoReadEntity> guardar(MovimientoReadEntity entity) {
        return Uni.createFrom().completionStage(() ->
                container.createItem(entity)
                        .map(response -> entity)
                        .toFuture()
        );
    }

    public record ResumenMovimiento(long cantidad, double total) {}
}
