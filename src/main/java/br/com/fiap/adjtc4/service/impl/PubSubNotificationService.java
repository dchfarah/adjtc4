package br.com.fiap.adjtc4.service.impl;

import br.com.fiap.adjtc4.model.Feedback;
import br.com.fiap.adjtc4.service.NotificationService;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.PubsubMessage;
import com.google.pubsub.v1.TopicName;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@ApplicationScoped
public class PubSubNotificationService implements NotificationService {

    private static final Logger LOGGER = Logger.getLogger(PubSubNotificationService.class.getName());

    @ConfigProperty(name = "google.cloud.project-id")
    String projectId;

    @ConfigProperty(name = "feedback.critical.topic", defaultValue = "critical-feedback-topic")
    String topicId;

    @Override
    public void sendCriticalAlert(Feedback feedback) {
        TopicName topicName = TopicName.of(projectId, topicId);
        Publisher publisher = null;

        try {
            publisher = Publisher.newBuilder(topicName).build();

            String messagePayload = String.format(
                    "{\"id\": %d, \"description\": \"%s\", \"rating\": %d, \"urgency\": \"%s\", \"createdAt\": \"%s\"}",
                    feedback.id,
                    feedback.description.replace("\"", "\\\""),
                    feedback.rating,
                    feedback.urgency,
                    feedback.createdAt
            );

            ByteString data = ByteString.copyFromUtf8(messagePayload);
            PubsubMessage pubsubMessage = PubsubMessage.newBuilder()
                    .setData(data)
                    .build();

            publisher.publish(pubsubMessage).get(10, TimeUnit.SECONDS);

            LOGGER.info("✅ Critical alert published successfully - Feedback ID: " + feedback.id);

        } catch (Exception e) {
            LOGGER.severe("❌ Error publishing critical alert to Pub/Sub: " + e.getMessage());
        } finally {
            if (publisher != null) {
                try {
                    publisher.shutdown();
                    publisher.awaitTermination(10, TimeUnit.SECONDS);
                } catch (Exception e) {
                    LOGGER.warning("Error shutting down publisher: " + e.getMessage());
                }
            }
        }
    }
}