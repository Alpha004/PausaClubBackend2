package com.pausaclub.infra.adapters.out.cosmos;

import com.azure.cosmos.CosmosClient;
import com.azure.cosmos.CosmosContainer;
import com.azure.cosmos.models.CosmosQueryRequestOptions;
import com.azure.cosmos.models.SqlParameter;
import com.azure.cosmos.models.SqlQuerySpec;
import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.domain.ports.out.MovimientoReadPort;
import com.pausaclub.infra.adapters.in.model.ResumenMontos;
import com.pausaclub.infra.adapters.out.cosmos.mapper.MovimientoReadMapper;
import com.pausaclub.infra.entities.cosmosdb.MovimientoReadEntity;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import com.pausaclub.shared.constants.Constants;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@RequiredArgsConstructor
public class MovimientoReadRepository implements MovimientoReadPort {

    private final CosmosClient cosmosClient;
    private final MovimientoReadMapper movimientoReadMapper;

    private CosmosContainer container;

    @PostConstruct
    void init() {
        this.container = cosmosClient.getDatabase(Constants.COSMOS_DATABASE)
                .getContainer(Constants.COSMOS_CONTAINER);
    }

    @Override
    public Uni<MovimientoRead> obtenerPorId(Long id) {
        return Uni.createFrom().item(() -> {
            SqlQuerySpec query = new SqlQuerySpec(
                    "SELECT * FROM c WHERE c.id = @id",
                    List.of(new SqlParameter("@id", String.valueOf(id)))
            );
            MovimientoReadEntity entity = container.queryItems(query, new CosmosQueryRequestOptions(), MovimientoReadEntity.class)
                    .stream()
                    .findFirst()
                    .orElse(null);
            return entity != null ? movimientoReadMapper.toDomain(entity) : null;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    @Override
    public Multi<MovimientoRead> listar(String tipoMovimiento, String categoria,
                                        String estado, int offset, int size) {
        return Uni.createFrom().item(() -> {
                    SqlQuerySpec query = buildFilterQuery(
                            "SELECT * FROM c",
                            tipoMovimiento, categoria, estado
                    );
                    query.setQueryText(query.getQueryText()
                            + " ORDER BY c.fechaMovimiento DESC"
                            + " OFFSET " + offset + " LIMIT " + size);

                    return container.queryItems(query, new CosmosQueryRequestOptions(), MovimientoReadEntity.class)
                            .stream()
                            .map(movimientoReadMapper::toDomain)
                            .toList();
                })
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool())
                .onItem().transformToMulti(list -> Multi.createFrom().iterable(list));
    }

    @Override
    public Uni<Long> contar(String tipoMovimiento, String categoria, String estado) {
        return Uni.createFrom().item(() -> {
            SqlQuerySpec query = buildFilterQuery(
                    "SELECT VALUE COUNT(1) FROM c",
                    tipoMovimiento, categoria, estado
            );
            return container.queryItems(query, new CosmosQueryRequestOptions(), Object.class)
                    .stream()
                    .findFirst()
                    .map(o -> ((Number) o).longValue())
                    .orElse(0L);
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    @Override
    public Uni<ResumenMontos> obtenerResumen(LocalDate fechaInicio, LocalDate fechaFin,
                                             String tipoMovimiento) {
        return Uni.createFrom().item(() -> {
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

            ResumenMovimiento raw = container.queryItems(query, new CosmosQueryRequestOptions(), ResumenMovimiento.class)
                    .stream()
                    .findFirst()
                    .orElse(null);

            ResumenMontos rm = new ResumenMontos();
            if (raw == null) {
                rm.setCantidad(0);
                rm.setTotal(0.0);
            } else {
                rm.setCantidad((int) raw.cantidad());
                rm.setTotal(raw.total());
            }
            return rm;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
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
        return Uni.createFrom().item(() -> {
            container.createItem(entity);
            return entity;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    @io.quarkus.runtime.annotations.RegisterForReflection
    public record ResumenMovimiento(long cantidad, double total) {}
}