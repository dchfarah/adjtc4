package br.com.fiap.adjtc4.serverless;

import com.google.cloud.functions.CloudEventsFunction;
import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.*;
import io.cloudevents.CloudEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.logging.Logger;

@Named("criticalAlertHandler")
@ApplicationScoped
public class CriticalAlertHandler implements CloudEventsFunction {

    private static final Logger LOGGER = Logger.getLogger(CriticalAlertHandler.class.getName());

    @ConfigProperty(name = "sendgrid.api.key")
    String sendGridApiKey;

    @ConfigProperty(name = "mail.sender.address")
    String senderEmail;

    @ConfigProperty(name = "mail.receiver.address")
    String receiverEmail;

    @Override
    public void accept(CloudEvent event) throws Exception {
        String rawData = new String(event.getData().toBytes(), StandardCharsets.UTF_8);

        LOGGER.info("Cloud Event received. Processing critical alert...");
        LOGGER.fine("Raw data: " + rawData);

        String description = "Check logs for detailed feedback content.";
        String urgency = "CRITICAL";
        String timestamp = LocalDateTime.now().toString();

        dispatchEmail(description, urgency, timestamp);
    }

    private void dispatchEmail(String description, String urgency, String timestamp) {
        LOGGER.info("Starting e-mail dispatch via SendGrid...");

        Email from = new Email(senderEmail);
        String subject = "CRITICAL ALERT: New Student Evaluation Received";
        Email to = new Email(receiverEmail);

        Content content = new Content("text/plain", String.format(
                "A new critical feedback has been processed.\n\nDetails:\n- Description: %s\n- Urgency: %s\n- Date: %s",
                description, urgency, timestamp
        ));

        Mail mail = new Mail(from, subject, to, content);
        SendGrid sg = new SendGrid(sendGridApiKey);
        Request request = new Request();

        try {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            Response response = sg.api(request);

            LOGGER.info("SendGrid dispatch status: " + response.getStatusCode());
        } catch (IOException ex) {
            LOGGER.severe("Failed to send alert e-mail: " + ex.getMessage());
        }
    }
}