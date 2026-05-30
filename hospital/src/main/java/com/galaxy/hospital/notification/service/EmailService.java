package com.galaxy.hospital.notification.service;

import com.galaxy.hospital.notification.event.AppointmentEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendAppointmentConfirmation(AppointmentEvent event) {

        log.info("Attempting email with username: {}",
                System.getenv("MAIL_USERNAME"));

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message, true, "UTF-8");

            helper.setTo(event.getPatientEmail());
            helper.setSubject("Appointment Confirmed — CityHospital");
            helper.setText(buildBookingEmailBody(event), true); // true = HTML

            mailSender.send(message);
            log.info("Confirmation email sent to: {}",
                    event.getPatientEmail());

        } catch (MessagingException e) {
            log.error("Failed to send email to: {}",
                    event.getPatientEmail(), e);
            throw new RuntimeException("Email sending failed", e);
        }
    }

    public void sendCancellationEmail(AppointmentEvent event) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message, true, "UTF-8");

            helper.setTo(event.getPatientEmail());
            helper.setSubject("Appointment Cancelled — CityHospital");
            helper.setText(buildCancellationEmailBody(event), true);

            mailSender.send(message);
            log.info("Cancellation email sent to: {}",
                    event.getPatientEmail());

        } catch (MessagingException e) {
            log.error("Failed to send cancellation email to: {}",
                    event.getPatientEmail(), e);
            throw new RuntimeException("Email sending failed", e);
        }
    }

    private String buildBookingEmailBody(AppointmentEvent event) {
        return """
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2 style="color: #2E86AB;">
                        Appointment Confirmed ✅
                    </h2>
                    <p>Dear <b>%s</b>,</p>
                    <p>Your appointment has been successfully booked.</p>
                    <table style="border-collapse: collapse; width: 100%%;">
                        <tr>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                <b>Doctor</b>
                            </td>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                Dr. %s
                            </td>
                        </tr>
                        <tr>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                <b>Specialization</b>
                            </td>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                %s
                            </td>
                        </tr>
                        <tr>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                <b>Date</b>
                            </td>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                %s
                            </td>
                        </tr>
                        <tr>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                <b>Time</b>
                            </td>
                            <td style="padding: 8px; border: 1px solid #ddd;">
                                %s
                            </td>
                        </tr>
                    </table>
                    <br>
                    <p>Please arrive 10 minutes early.</p>
                    <p style="color: #888;">CityHospital Management System</p>
                </body>
                </html>
                """.formatted(
                event.getPatientName(),
                event.getDoctorName(),
                event.getDoctorSpecialization(),
                event.getAppointmentDate(),
                event.getAppointmentTime()
        );
    }

    private String buildCancellationEmailBody(AppointmentEvent event) {
        return """
                <html>
                <body style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2 style="color: #E63946;">
                        Appointment Cancelled ❌
                    </h2>
                    <p>Dear <b>%s</b>,</p>
                    <p>Your appointment with <b>%s</b> on <b>%s</b>
                    at <b>%s</b> has been cancelled.</p>
                    <p>Please book a new appointment if needed.</p>
                    <p style="color: #888;">CityHospital Management System</p>
                </body>
                </html>
                """.formatted(
                event.getPatientName(),
                event.getDoctorName(),
                event.getAppointmentDate(),
                event.getAppointmentTime()
        );
    }
}