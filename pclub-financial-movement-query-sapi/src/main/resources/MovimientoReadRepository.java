package com.pausaclub.infra.adapters.out.cosmos;

import com.azure.cosmos.CosmosClient;
import com.azure.cosmos.CosmosContainer;
import com.azure.cosmos.models.CosmosItemResponse;
import com.azure.cosmos.models.PartitionKey;
import com.pausaclub.infra.entities.cosmosdb.MovimientoReadEntity;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class MovimientoReadRepository {

    @ConfigProperty(name = "quarkus.azure.cosmos.database")
    String databaseName;

    @Inject
    CosmosClient cosmosClient; // Provided automatically by the extension

    private CosmosContainer container;

    @PostConstruct
    void init() {
        // Initialize or read your database and container
        this.container = cosmosClient.getDatabase(databaseName)
                .getContainer("movimiento-reporte");
    }

    public void createMovimientoReadEntity(MovimientoReadEntity entity) {
        container.createItem(entity, new PartitionKey(entity.getAgregadoId()), null);
    }

    public MovimientoReadEntity getMovimientoReadEntity(String id, String agregadoId) {
        CosmosItemResponse<MovimientoReadEntity> response = container.readItem(id, new PartitionKey(agregadoId), MovimientoReadEntity.class);
        return response.getItem();
    }
}


