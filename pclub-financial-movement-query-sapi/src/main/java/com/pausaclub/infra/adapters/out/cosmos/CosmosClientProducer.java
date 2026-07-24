package com.pausaclub.infra.adapters.out.cosmos;

import com.azure.cosmos.CosmosAsyncClient;
import com.azure.cosmos.CosmosClientBuilder;
import io.quarkus.vault.VaultKVSecretEngine;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

import static com.pausaclub.shared.constants.Constants.VAULT_PATH;

@ApplicationScoped
@Slf4j
public class CosmosClientProducer {

    @Inject
    VaultKVSecretEngine vaultKVSecretEngine;

    @Produces
    @ApplicationScoped
    public CosmosAsyncClient produceCosmosClient() {
        Map<String, String> secrets = vaultKVSecretEngine.readSecret(VAULT_PATH);

        String endpoint = secrets.get("endpoint");
        String key = secrets.get("key");

        log.info("Vault secrets loaded - endpoint: {}, key: {}...",
                endpoint, key.substring(0, 10));

        return new CosmosClientBuilder()
                .endpoint(endpoint)
                .key(key)
                .buildAsyncClient();
    }

}
