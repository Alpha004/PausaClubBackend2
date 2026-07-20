package com.pausaclub.infra.adapters.in.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pausaclub.infra.adapters.in.kafka.mapper.KafkaEventMapper;
import com.pausaclub.infra.adapters.out.cosmos.MovimientoReadRepository;
import com.pausaclub.infra.entities.cosmosdb.MovimientoReadEntity;
import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.annotations.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class MovimientoKafkaConsumer {

    private final ObjectMapper objectMapper;
    private final KafkaEventMapper kafkaEventMapper;
    private final MovimientoReadRepository movimientoReadRepository;

    @Incoming("movimientos")
    @Blocking
    public void procesarEvento(String mensaje) {
        log.info("Evento recibido de Kafka: {}", mensaje);
        try {
            String json = mensaje;
            if (json.startsWith("\"")) {
                json = objectMapper.readValue(json, String.class);
            }
            KafkaEvent event = objectMapper.readValue(json, KafkaEvent.class);
            MovimientoReadEntity entity = kafkaEventMapper.toEntity(event);
            log.info("Mapeando evento {} para movimiento id={}", event.getTipoEvento(), entity.getId());
            movimientoReadRepository.guardar(entity)
                    .subscribe().with(
                            saved -> log.info("Movimiento guardado en CosmosDB: id={}", saved.getId()),
                            failure -> log.error("Error guardando en CosmosDB: {}", failure.getMessage(), failure)
                    );
        } catch (Exception e) {
            log.error("Error procesando evento de Kafka: {}", e.getMessage(), e);
        }
    }
}
