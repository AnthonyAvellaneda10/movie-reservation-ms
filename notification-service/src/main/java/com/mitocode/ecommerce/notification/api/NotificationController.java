package com.mitocode.ecommerce.notification.api;

import com.mitocode.ecommerce.notification.api.dto.NotificationResponse;
import com.mitocode.ecommerce.notification.api.dto.SendNotificationRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody SendNotificationRequest request) {
        log.info("Notificación → orderId: {}, customerId: {}, msg: {}",
                request.orderId(), request.customerId(), request.message());

        NotificationResponse response = new NotificationResponse(
                UUID.randomUUID(),
                request.message(),
                Instant.now()
        );

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }
}
