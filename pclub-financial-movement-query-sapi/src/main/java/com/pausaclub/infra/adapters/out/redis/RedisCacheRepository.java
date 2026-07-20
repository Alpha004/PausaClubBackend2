package com.pausaclub.infra.adapters.out.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.redis.client.reactive.ReactiveRedisClient;
import io.smallrye.mutiny.Uni;
import io.vertx.mutiny.redis.client.Response;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class RedisCacheRepository {

    private final ReactiveRedisClient redisClient;
    private final ObjectMapper objectMapper;

    public <T> Uni<T> obtener(String key, Class<T> tipo) {
        log.debug("Buscando en Redis key: {}", key);
        return redisClient.get(key)
                .onItem().transform(response -> {
                    if (response == null) {
                        log.debug("Redis MISS para key: {}", key);
                        return null;
                    }
                    log.debug("Redis HIT para key: {}", key);
                    try {
                        String json = response.toString();
                        return objectMapper.readValue(json, tipo);
                    } catch (Exception e) {
                        log.error("Error deserializando valor de Redis para key {}: {}", key, e.getMessage());
                        return null;
                    }
                })
                .onFailure().recoverWithItem(throwable -> {
                    log.warn("Error consultando Redis para key {}: {}", key, throwable.getMessage());
                    return null;
                });
    }

    public Uni<Boolean> guardar(String key, Object valor, int ttlSegundos) {
        try {
            String json = objectMapper.writeValueAsString(valor);
            log.debug("Guardando en Redis key: {} con TTL: {}s", key, ttlSegundos);
            return redisClient.setex(key, String.valueOf(ttlSegundos), json)
                    .onItem().transform(response -> {
                        log.info("Redis SET exitoso para key: {}", key);
                        return true;
                    })
                    .onFailure().recoverWithItem(throwable -> {
                        log.error("Error guardando en Redis para key {}: {}", key, throwable.getMessage());
                        return false;
                    });
        } catch (Exception e) {
            log.error("Error serializando valor para Redis key {}: {}", key, e.getMessage());
            return Uni.createFrom().item(false);
        }
    }
}
