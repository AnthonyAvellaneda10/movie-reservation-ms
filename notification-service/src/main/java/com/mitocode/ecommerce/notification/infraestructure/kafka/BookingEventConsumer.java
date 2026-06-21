package com.mitocode.ecommerce.notification.infraestructure.kafka;

import com.mitocode.ecommerce.notification.chaos.KafkaChaosService;
import com.mitocode.ecommerce.notification.domain.event.BookingCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;

@Component
public class BookingEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventConsumer.class);

    private final KafkaChaosService chaosService;

    public BookingEventConsumer(KafkaChaosService chaosService) {
        this.chaosService = chaosService;
    }

    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 2000L, multiplier = 2.0),
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = "bookings.completed", groupId = "notification-service")
    public void onBookingCompleted(BookingCompletedEvent event) {
        chaosService.throwIfEnabled();
        log.info("Evento de reserva completada recibido → topic: bookings.completed, bookingId: {}, customerId: {}, movieTitle: {}, totalAmount: {}", 
                event.bookingId(), event.customerId(), event.movieTitle(), event.totalAmount());
        // Simulación de envío de correo/SMS
    }

    @DltHandler
    public void onDeadLetter(BookingCompletedEvent event) {
        log.error("Mensaje enviado a DLT → topic: bookings.completed.DLT, bookingId: {}, customerId: {}",
                event.bookingId(), event.customerId());
    }
}
