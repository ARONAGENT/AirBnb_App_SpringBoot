package com.majorproject.airbnbApp.notification;

import com.majorproject.airbnbApp.entities.Booking;
import com.majorproject.airbnbApp.entities.User;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.name:StayScape}")
    private String appName;

    // ── Date formatter for email templates ───────────────────────────────────
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    // ─────────────────────────────────────────────────────────────────────────
    // sendWelcomeEmail
    // Called after Google OAuth2 signup (new user only)
    // ─────────────────────────────────────────────────────────────────────────
    @Async
    public void sendWelcomeEmail(User user) {
        try {
            Context ctx = new Context();
            ctx.setVariable("name",    user.getName());
            ctx.setVariable("email",   user.getEmail());
            ctx.setVariable("appName", appName);

            String html = templateEngine.process("welcome-email", ctx);

            sendHtmlEmail(
                    user.getEmail(),
                    "Welcome to " + appName + "! 🎉",
                    html
            );

            log.info("[Email] Welcome email sent to {}", user.getEmail());

        } catch (Exception e) {
            // Never crash the main flow — email is best-effort
            log.error("[Email] Failed to send welcome email to {}: {}",
                    user.getEmail(), e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // sendBookingConfirmationEmail
    // Called inside capturePayment() after Stripe confirms payment
    // ─────────────────────────────────────────────────────────────────────────
    @Async
    public void sendBookingConfirmationEmail(Booking booking) {
        try {
            User user = booking.getUser();

            // Calculate number of nights
            long nights = booking.getCheckInDate()
                    .until(booking.getCheckOutDate())
                    .getDays();

            Context ctx = new Context();
            ctx.setVariable("name",         user.getName());
            ctx.setVariable("email",        user.getEmail());
            ctx.setVariable("appName",      appName);
            ctx.setVariable("bookingId",    booking.getId());
            ctx.setVariable("hotelName",    booking.getHotel().getName());
            ctx.setVariable("hotelCity",    booking.getHotel().getCity());
            ctx.setVariable("hotelAddress", booking.getHotel().getContactInfo().getAddress());
            ctx.setVariable("roomType",     booking.getRoom().getType());
            ctx.setVariable("checkIn",      booking.getCheckInDate().format(DATE_FMT));
            ctx.setVariable("checkOut",     booking.getCheckOutDate().format(DATE_FMT));
            ctx.setVariable("nights",       nights);
            ctx.setVariable("roomCount",    booking.getRoomCount());
            ctx.setVariable("amount",       booking.getAmount());
            ctx.setVariable("guests",       booking.getGuests()); // Set<Guest>

            String html = templateEngine.process("booking-confirmation-email", ctx);

            sendHtmlEmail(
                    user.getEmail(),
                    "Booking Confirmed #" + booking.getId() + " — " + booking.getHotel().getName(),
                    html
            );

            log.info("[Email] Booking confirmation sent to {} for bookingId={}",
                    user.getEmail(), booking.getId());

        } catch (Exception e) {
            log.error("[Email] Failed to send booking confirmation for bookingId={}: {}",
                    booking.getId(), e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Internal helper — builds and sends the MIME message
    // ─────────────────────────────────────────────────────────────────────────
    private void sendHtmlEmail(String to, String subject, String htmlBody) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail, "StayScape");   // ← only change
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);

        mailSender.send(message);
    }
}