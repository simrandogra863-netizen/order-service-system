package com.example.order_service_system.kafka;


import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import com.example.order_service_system.event.OrderPlacedEvent;

/**
 * Configures HOW we listen for Kafka messages as a consumer. In this
 * learning project, the SAME service both produces and consumes the
 * "order-events" topic — that's intentional, so you can see the whole
 * flow without needing a second microservice running yet. In Phase 5,
 * when we split into multiple services, a separate Inventory/Payment
 * service would have its own, similar consumer config listening to this
 * same topic.
 */
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    @Bean
    public ConsumerFactory<String, OrderPlacedEvent> consumerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);

        // The "group id" matters a lot conceptually: if you ran TWO copies
        // of this service with the SAME group id, Kafka would split the
        // messages between them (each message goes to only one instance)
        // — that's how Kafka lets you scale consumers horizontally.
        config.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);

        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        config.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
        config.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);

        // Security setting: by default, Jackson's JSON deserializer refuses
        // to build objects from classes it doesn't explicitly trust
        // (protects against deserializing malicious data into arbitrary
        // classes). We tell it: "our own event package is safe."
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "com.portfolio.orderservice.event");

        // If the topic has old messages from before this consumer started,
        // "earliest" means: read them all from the beginning the first
        // time this consumer group connects. Once it's read something, it
        // remembers its position (its "offset") and won't re-read it.
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        return new DefaultKafkaConsumerFactory<>(config);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, OrderPlacedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }
}

