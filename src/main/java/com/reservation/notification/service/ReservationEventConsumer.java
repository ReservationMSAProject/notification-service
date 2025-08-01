package com.reservation.notification.service;

import com.reservation.notification.controller.KafkaEventController;
import com.reservation.notification.dto.ReservationEventDto;
import com.reservation.notification.mail.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationEventConsumer {

    private final MailService mailService;

    @KafkaListener(
        topics = "reservation-events", 
        groupId = "notification-service-group-new",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleReservationEvent(ReservationEventDto event) {
        log.info("Received reservation event: {}", event);
        KafkaEventController.setLastEvent(event);

        // 이벤트 타입에 따른 처리
        switch (event.eventType()) {
            case "CREATE" -> handleReservationCreated(event);
            case "CANCEL" -> handleReservationCancelled(event);
            case "UPDATE" -> handleReservationUpdated(event);
            default -> log.warn("Unknown event type: {}", event.eventType());
        }
    }

    private void handleReservationCreated(ReservationEventDto event) {
        log.info("Processing reservation created event for reservation ID: {}", event.reservationId());
        mailService.sendEmailCreate(event);
    }

    private void handleReservationCancelled(ReservationEventDto event) {
        log.info("Processing reservation cancelled event for reservation ID: {}", event.reservationId());
        mailService.sendEmailCancel(event);
    }

    private void handleReservationUpdated(ReservationEventDto event) {
        log.info("Processing reservation updated event for reservation ID: {}", event.reservationId());
        // 예약 변경 알림 처리 로직
    }
}
