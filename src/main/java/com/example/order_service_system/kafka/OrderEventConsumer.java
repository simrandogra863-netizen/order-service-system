package com.example.order_service_system.kafka;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.example.order_service_system.event.OrderPlacedEvent;

/**
 * @KafkaListener is doing a lot of invisible work here: Spring subscribes
 * this method to the "order-events" topic on startup, and Kafka pushes new
 * messages to it automatically as they arrive — you never write a polling
 * loop yourself.
 *
 * In a real multi-service system, this class would live inside a SEPARATE
 * service (e.g. an Inventory Service or Notification Service), not inside
 * the Order Service. We're keeping it here for now purely so you can see
 * a full publish -> consume cycle without standing up a second Spring Boot
 * app yet. In Phase 5, this is exactly the class you'd "move" into its own
 * project.
 */
@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    @KafkaListener(topics = "${app.kafka.topic.order-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(OrderPlacedEvent event) {
        // In a real service, this is where you'd do something meaningful:
        // reserve inventory, send a confirmation email, charge a payment, etc.
        // For now, we just prove the message arrived.
        log.info("Consumed OrderPlacedEvent: {}", event);
    }
}

