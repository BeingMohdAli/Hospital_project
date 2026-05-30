package com.galaxy.hospital.notification.producer;

import com.galaxy.hospital.notification.event.AppointmentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final KafkaTemplate<String, AppointmentEvent> kafkaTemplate;

    public void sendAppointmentBooked(AppointmentEvent event) {
        log.info("Publishing appointment booked event for: {}",
                event.getPatientEmail());
        kafkaTemplate.send("appointment.booked", event);
    }

    public void sendAppointmentCancelled(AppointmentEvent event) {
        log.info("Publishing appointment cancelled event for: {}",
                event.getPatientEmail());
        kafkaTemplate.send("appointment.cancelled", event);
    }
}