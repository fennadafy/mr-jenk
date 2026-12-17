package com.buy01.media_service.event;

import com.buy01.media_service.service.MediaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductEventListener {

    private final MediaService mediaService;

    @KafkaListener(topics = "product.deleted", groupId = "media-service")
    public void handleProductDeleted(ProductDeletedEvent event) {
        System.out.println("========== PRODUCT DELETED EVENT RECEIVED ==========");
        log.info("Received product deletion event: {}", event.prID());

        mediaService.deleteAllPrImages(event.prID());
    }
}