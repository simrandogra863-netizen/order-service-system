package com.example.order_service_system.kafka;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.example.order_service_system.event.OrderPlacedEvent;
import com.example.order_service_system.model.Order;

/**
 * The one place in the app responsible for publishing order events. Note
 * how little this class knows: it doesn't know who's listening, how many
 * consumers there are, or what they do with the event. That's the whole
 * point of Kafka — this class's job ends the moment the message is handed
 * off to the broker.
 */
@Component
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    @Value("${app.kafka.topic.order-events}")
    private String topic;

    public OrderEventProducer(KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderPlaced(Order order) {
        OrderPlacedEvent event = new OrderPlacedEvent(
                order.getId(),
                order.getCustomerName(),
                order.getProductName(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt()
        );

        // The first argument (order.getId() as a String) is the Kafka
        // MESSAGE KEY. Kafka uses the key to decide which "partition" a
        // message goes to — messages with the same key always land on the
        // same partition, which guarantees they're processed in order
        // relative to each other. Here, using the order id as the key
        // means all events about order #5, for example, stay in sequence.
        kafkaTemplate.send(topic, String.valueOf(order.getId()), event);

        log.info("Published OrderPlacedEvent for order id {}", order.getId());
    }
}

