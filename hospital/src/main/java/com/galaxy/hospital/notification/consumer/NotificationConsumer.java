package com.galaxy.hospital.notification.consumer;

import com.galaxy.hospital.notification.event.AppointmentEvent;
import com.galaxy.hospital.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailService emailService;

    @KafkaListener(
            topics = "appointment.booked",
            groupId = "hospital-group"
    )
    public void handleAppointmentBooked(AppointmentEvent event) {
        log.info("Received booking event for: {}",
                event.getPatientEmail());
        emailService.sendAppointmentConfirmation(event);
    }

    @KafkaListener(
            topics = "appointment.cancelled",
            groupId = "hospital-group"
    )
    public void handleAppointmentCancelled(AppointmentEvent event) {
        log.info("Received cancellation event for: {}",
                event.getPatientEmail());
        emailService.sendCancellationEmail(event);
    }
}