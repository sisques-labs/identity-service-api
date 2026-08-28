package com.sisqueslabs.identity.shared.infrastructure.kafka;

import com.sisqueslabs.identity.contexts.auth.domain.events.AccountRegisteredEvent;
import java.util.Map;
import java.util.Optional;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.extensions.kafka.eventhandling.producer.TopicResolver;
import org.springframework.stereotype.Component;

/**
 * Maps a domain event to its Kafka topic, following the {@code <service>.<context>.<event-kebab>}
 * naming convention (plan section 4) — a single place to register new event → topic mappings as
 * more events get wired to Kafka, keeping the convention consistent across contexts.
 *
 * <p>Only registers events actually published to Kafka today. An event with no explicit mapping
 * here isn't expected to reach this resolver at all — publishers only call {@code
 * KafkaPublisher.send(...)} for the specific event types they're wired to (e.g. {@link
 * com.sisqueslabs.identity.contexts.auth.infrastructure.messaging.kafka.AccountEventKafkaPublisher}),
 * so an unmapped type here would be a wiring bug, not a legitimate case to silently default.
 */
@Component
public class EventTopicResolver implements TopicResolver {

    private static final Map<Class<?>, String> TOPICS_BY_EVENT_TYPE = Map.of(
            AccountRegisteredEvent.class, "identity.auth.account-registered");

    @Override
    public Optional<String> apply(EventMessage<?> eventMessage) {
        String topic = TOPICS_BY_EVENT_TYPE.get(eventMessage.getPayloadType());
        if (topic == null) {
            throw new IllegalStateException(
                    "No Kafka topic mapped for event type " + eventMessage.getPayloadType()
                            + " — register it in " + EventTopicResolver.class.getSimpleName());
        }
        return Optional.of(topic);
    }
}
