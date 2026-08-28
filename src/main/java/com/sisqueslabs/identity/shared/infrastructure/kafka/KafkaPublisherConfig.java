package com.sisqueslabs.identity.shared.infrastructure.kafka;

import org.axonframework.extensions.kafka.KafkaProperties;
import org.axonframework.extensions.kafka.eventhandling.KafkaMessageConverter;
import org.axonframework.extensions.kafka.eventhandling.producer.DefaultProducerFactory;
import org.axonframework.extensions.kafka.eventhandling.producer.KafkaPublisher;
import org.axonframework.extensions.kafka.eventhandling.producer.ProducerFactory;
import org.axonframework.extensions.kafka.eventhandling.producer.TopicResolver;
import org.axonframework.serialization.Serializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Builds the producer-side Kafka beans ourselves, reusing only what axon-kafka's autoconfigured
 * {@code KafkaMessageConverter} and {@code KafkaProperties} give us for free — not the
 * extension's own {@code kafkaProducerFactory()}/{@code kafkaPublisher()} beans.
 *
 * <p>Why: every producer-side bean in axon-kafka's {@code KafkaAutoConfiguration}
 * (including {@code ProducerFactory} and {@code TopicResolver} — confirmed empirically via
 * {@code --debug}'s condition evaluation report, not just its {@code kafkaEventPublisher()})
 * is gated behind {@code axon.kafka.publisher.enabled=true}. That property ALSO gates {@code
 * kafkaEventPublisher()} — a generic, type-unaware handler that auto-attaches to the configured
 * processing group and forwards <em>every</em> event flowing through it to Kafka. Since {@code
 * AccountEventKafkaPublisher} already lives in that same processing group, the two would both
 * fire for {@code AccountRegisteredEvent} and publish it twice. So: {@code publisher.enabled}
 * stays {@code false} (only {@code axon.kafka.fetcher.enabled=true} is set, just to keep the
 * autoconfiguration class itself active — see application.yml), and we build our own {@code
 * ProducerFactory}/{@code KafkaPublisher}, reusing the {@code KafkaProperties} bean for producer
 * config and the autoconfigured {@code KafkaMessageConverter}.
 */
@Configuration
public class KafkaPublisherConfig {

    @Bean(destroyMethod = "shutDown")
    public ProducerFactory<String, byte[]> kafkaProducerFactory(KafkaProperties kafkaProperties) {
        return DefaultProducerFactory.<String, byte[]>builder()
                .configuration(kafkaProperties.buildProducerProperties())
                .build();
    }

    @Bean(destroyMethod = "shutDown")
    public <K, V> KafkaPublisher<K, V> kafkaPublisher(
            @Qualifier("eventSerializer") Serializer serializer,
            ProducerFactory<K, V> producerFactory,
            KafkaMessageConverter<K, V> messageConverter,
            TopicResolver topicResolver) {
        return KafkaPublisher.<K, V>builder()
                .serializer(serializer)
                .producerFactory(producerFactory)
                .messageConverter(messageConverter)
                .topicResolver(topicResolver)
                .build();
    }
}
