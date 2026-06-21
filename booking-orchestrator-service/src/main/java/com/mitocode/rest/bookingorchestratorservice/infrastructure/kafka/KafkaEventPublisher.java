package com.mitocode.rest.bookingorchestratorservice.infrastructure.kafka;

import com.mitocode.rest.bookingorchestratorservice.application.EventPublisher;
import com.mitocode.rest.bookingorchestratorservice.domain.event.BookingCompletedEvent;
import com.mitocode.rest.bookingorchestratorservice.domain.event.BookingFailedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);

    private static final String TOPIC_BOOKINGS_COMPLETED = "bookings.completed";
    private static final String TOPIC_BOOKINGS_FAILED = "bookings.failed";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishBookingCompleted(BookingCompletedEvent event) {
        kafkaTemplate.send(TOPIC_BOOKINGS_COMPLETED, event.bookingId().toString(), event);
        log.info("Evento de reserva completada publicado → topic: {}, bookingId: {}", TOPIC_BOOKINGS_COMPLETED, event.bookingId());
    }

    @Override
    public void publishBookingFailed(BookingFailedEvent event) {
        kafkaTemplate.send(TOPIC_BOOKINGS_FAILED, event.customerId().toString(), event);
        log.warn("Evento de reserva fallida publicado → topic: {}, failedStep: {}, reason: {}", TOPIC_BOOKINGS_FAILED, event.failedStep(), event.errorMessage());
    }
}
