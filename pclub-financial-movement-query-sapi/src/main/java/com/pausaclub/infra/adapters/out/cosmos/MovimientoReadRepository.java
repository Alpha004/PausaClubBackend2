package com.pausaclub.infra.adapters.out.cosmos;

import com.azure.cosmos.CosmosClient;
import com.azure.cosmos.CosmosContainer;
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

//    public void createTask(Task task) {
//        container.createItem(task, new PartitionKey(task.getCategory()), null);
//    }
//
//    public Task getTask(String id, String category) {
//        CosmosItemResponse<Task> response = container.readItem(id, new PartitionKey(category), Task.class);
//        return response.getItem();
//    }
}


