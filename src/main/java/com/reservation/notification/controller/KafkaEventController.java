package com.reservation.notification.controller;

import com.reservation.notification.dto.ReservationEventDto;
import com.reservation.notification.service.ReservationEventConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/notification/api")
public class KafkaEventController {

    private final ReservationEventConsumer reservationEventConsumer;
    private static final ConcurrentHashMap<String, ReservationEventDto> lastEventMap = new ConcurrentHashMap<>();

    // ReservationEventConsumer에서 이벤트를 받을 때마다 lastEvent에 저장할 수 있도록 setter 제공
    public static void setLastEvent(ReservationEventDto event) {
        if (event != null && event.email() != null) {
            lastEventMap.put(event.email(), event);
        }
    }

    @GetMapping("/test-consumer")
    public String testConsumer() {
        return "Kafka Consumer is ready to receive events on topic: reservation-events";
    }

    // 테스트용
    @GetMapping("/last-event")
    public ReservationEventDto getLastEvent(@RequestParam("email") String email) {

        return lastEventMap.get(email);
    }
}
