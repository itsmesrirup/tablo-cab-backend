package com.dass.cabreservation.tablo_cab_backend.service;

import com.dass.cabreservation.tablo_cab_backend.model.RideBooking;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmailService {

    @Value("${sendgrid.api.key}")
    private String sendGridApiKey;

    @Value("${sender.email.address}")
    private String fromEmailAddress;

    public void sendRideConfirmedNotification(RideBooking ride) {
        if (ride.getCustomer() == null || ride.getCustomer().getEmail() == null) return;
        
        String customerEmail = ride.getCustomer().getEmail();
        String subject = "Course Confirmée - " + ride.getCompany().getName();
        
        String body = String.format(
            "<div style='font-family: Arial, sans-serif;'>" +
                "<h2>Votre taxi est confirmé !</h2>" +
                "<p>Bonjour <strong>%s</strong>,</p>" +
                "<p>Votre réservation de taxi auprès de <strong>%s</strong> a bien été acceptée.</p>" +
                "<p><strong>Départ :</strong> %s<br>" +
                "<strong>Arrivée :</strong> %s<br>" +
                "<strong>Tarif estimé :</strong> %.2f €</p>" +
                "<p>Merci de votre confiance !</p>" +
            "</div>",
            ride.getCustomer().getName(),
            ride.getCompany().getName(),
            ride.getPickupAddress(),
            ride.getDropoffAddress(),
            ride.getTotalPrice()
        );
        sendEmail(customerEmail, subject, body);
    }

    public void sendRideCancelledNotification(RideBooking ride) {
        if (ride.getCustomer() == null || ride.getCustomer().getEmail() == null) return;
        
        String customerEmail = ride.getCustomer().getEmail();
        String subject = "Mise à jour de votre réservation - " + ride.getCompany().getName();
        
        String body = String.format(
            "<div style='font-family: Arial, sans-serif;'>" +
                "<h2>Mise à jour concernant votre course</h2>" +
                "<p>Bonjour <strong>%s</strong>,</p>" +
                "<p>Nous regrettons de vous informer que la compagnie <strong>%s</strong> ne peut pas honorer votre demande de course pour le moment (compagnie complète ou indisponible).</p>" +
                "<p>Nous vous prions de nous excuser pour ce désagrément.</p>" +
            "</div>",
            ride.getCustomer().getName(),
            ride.getCompany().getName()
        );
        sendEmail(customerEmail, subject, body);
    }

    private void sendEmail(String toEmail, String subject, String body) {
        Email from = new Email(fromEmailAddress);
        Email to = new Email(toEmail);
        Content content = new Content("text/html", body);
        Mail mail = new Mail(from, subject, to, content);

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();
        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);
            System.out.println("Email sent! Status code: " + response.getStatusCode());
        } catch (IOException ex) {
            System.err.println("Error sending email: " + ex.getMessage());
        }
    }
}