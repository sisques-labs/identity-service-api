package com.sisqueslabs.identity.contexts.auth.infrastructure.messaging.kafka;

import com.sisqueslabs.identity.contexts.auth.domain.events.AccountRegisteredEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.extensions.kafka.eventhandling.producer.KafkaPublisher;
import org.springframework.stereotype.Component;

/**
 * Forwards {@link AccountRegisteredEvent} to Kafka after it's durably persisted in the event
 * store — the template pipeline (plan section 4/11) the rest of the event-sourcing series
 * replicates. Runs in the "kafka-publisher" processing group, configured as {@code tracking}
 * (application.yml): unlike the local projection, this one needs a persisted token so a restart
 * resumes exactly where it left off instead of silently dropping events published while down.
 *
 * <p>Deliberately calls {@code kafkaPublisher.send(...)} explicitly for just this one event type,
 * rather than enabling Axon Kafka's generic auto-attached publisher ({@code
 * axon.kafka.publisher.enabled}) — that would forward every event on the bus, which is broader
 * than what this milestone wires to Kafka.
 */
@Component
@ProcessingGroup("kafka-publisher")
public class AccountEventKafkaPublisher {

    private final KafkaPublisher<?, ?> kafkaPublisher;

    public AccountEventKafkaPublisher(KafkaPublisher<?, ?> kafkaPublisher) {
        this.kafkaPublisher = kafkaPublisher;
    }

    @EventHandler
    public void on(AccountRegisteredEvent event, EventMessage<AccountRegisteredEvent> eventMessage) {
        kafkaPublisher.send(eventMessage);
    }
}
