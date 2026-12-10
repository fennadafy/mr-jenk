package com.buy01.product_service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductEventPublisher {

    private static final String TOPIC = "product.deleted";

    private final KafkaTemplate<String, ProductDeletedEvent> kafkaTemplate;

    public void publishProductDeleted(String productId) {

        ProductDeletedEvent event = new ProductDeletedEvent(productId);

        kafkaTemplate.send(TOPIC, productId, event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish product deletion event for {}", productId, exception);
                    } else {
                        log.info("Published product deletion event for {}", productId);
                    }
                });
    }
}