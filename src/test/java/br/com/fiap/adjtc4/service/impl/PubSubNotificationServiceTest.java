package br.com.fiap.adjtc4.service.impl;

import br.com.fiap.adjtc4.model.Feedback;
import br.com.fiap.adjtc4.model.Urgency;
import com.google.api.core.ApiFuture;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.pubsub.v1.PubsubMessage;
import com.google.pubsub.v1.TopicName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PubSubNotificationServiceTest {

    private PubSubNotificationService service;

    @BeforeEach
    void setup() {
        service = new PubSubNotificationService();
        service.projectId = "test-project";
        service.topicId = "critical-feedback-topic";
    }

    @Test
    void shouldPublishCriticalAlertSuccessfully() throws Exception {
        Feedback feedback = new Feedback();
        feedback.id = 1L;
        feedback.description = "Critical feedback";
        feedback.rating = 1;
        feedback.urgency = Urgency.CRITICAL;
        feedback.createdAt = OffsetDateTime.now();

        Publisher publisher = mock(Publisher.class);

        Publisher.Builder builder = mock(Publisher.Builder.class);

        ApiFuture<String> future = mock(ApiFuture.class);

        when(future.get(10, TimeUnit.SECONDS))
                .thenReturn("message-id");

        when(publisher.publish(any(PubsubMessage.class)))
                .thenReturn(future);

        when(builder.build())
                .thenReturn(publisher);

        try (MockedStatic<Publisher> mockedStatic =
                     mockStatic(Publisher.class)) {

            mockedStatic.when(() ->
                            Publisher.newBuilder(any(TopicName.class)))
                    .thenReturn(builder);

            service.sendCriticalAlert(feedback);

            verify(publisher, times(1))
                    .publish(any(PubsubMessage.class));

            verify(publisher, times(1))
                    .shutdown();

            verify(publisher, times(1))
                    .awaitTermination(10, TimeUnit.SECONDS);
        }
    }

    @Test
    void shouldEscapeQuotesInDescription() throws Exception {

        Feedback feedback = new Feedback();
        feedback.id = 2L;
        feedback.description = "Problem with \"system\"";
        feedback.rating = 2;
        feedback.urgency = Urgency.CRITICAL;
        feedback.createdAt = OffsetDateTime.now();

        Publisher publisher = mock(Publisher.class);

        Publisher.Builder builder = mock(Publisher.Builder.class);

        ApiFuture<String> future = mock(ApiFuture.class);

        when(future.get(10, TimeUnit.SECONDS))
                .thenReturn("message-id");

        when(builder.build())
                .thenReturn(publisher);

        when(publisher.publish(any(PubsubMessage.class)))
                .thenReturn(future);

        try (MockedStatic<Publisher> mockedStatic =
                     mockStatic(Publisher.class)) {

            mockedStatic.when(() ->
                            Publisher.newBuilder(any(TopicName.class)))
                    .thenReturn(builder);

            service.sendCriticalAlert(feedback);

            verify(publisher).publish(argThat(message -> {

                String payload =
                        message.getData().toStringUtf8();

                return payload.contains("\\\"system\\\"");
            }));
        }
    }

    @Test
    void shouldHandlePublishExceptionGracefully() throws Exception {

        Feedback feedback = new Feedback();
        feedback.id = 3L;
        feedback.description = "Failure test";
        feedback.rating = 1;
        feedback.urgency = Urgency.CRITICAL;
        feedback.createdAt = OffsetDateTime.now();

        Publisher publisher = mock(Publisher.class);

        Publisher.Builder builder = mock(Publisher.Builder.class);

        when(builder.build())
                .thenReturn(publisher);

        when(publisher.publish(any(PubsubMessage.class)))
                .thenThrow(new RuntimeException("PubSub failure"));

        try (MockedStatic<Publisher> mockedStatic =
                     mockStatic(Publisher.class)) {

            mockedStatic.when(() ->
                            Publisher.newBuilder(any(TopicName.class)))
                    .thenReturn(builder);

            service.sendCriticalAlert(feedback);

            verify(publisher, times(1))
                    .publish(any(PubsubMessage.class));

            verify(publisher, times(1))
                    .shutdown();
        }
    }

    @Test
    void shouldHandlePublisherShutdownExceptionGracefully() throws Exception {

        Feedback feedback = new Feedback();
        feedback.id = 4L;
        feedback.description = "Shutdown test";
        feedback.rating = 1;
        feedback.urgency = Urgency.CRITICAL;
        feedback.createdAt = OffsetDateTime.now();

        Publisher publisher = mock(Publisher.class);

        Publisher.Builder builder = mock(Publisher.Builder.class);

        ApiFuture<String> future = mock(ApiFuture.class);

        when(future.get(10, TimeUnit.SECONDS))
                .thenReturn("message-id");

        when(builder.build())
                .thenReturn(publisher);

        when(publisher.publish(any(PubsubMessage.class)))
                .thenReturn(future);

        doThrow(new RuntimeException("Shutdown failure"))
                .when(publisher)
                .awaitTermination(10, TimeUnit.SECONDS);

        try (MockedStatic<Publisher> mockedStatic =
                     mockStatic(Publisher.class)) {

            mockedStatic.when(() ->
                            Publisher.newBuilder(any(TopicName.class)))
                    .thenReturn(builder);

            service.sendCriticalAlert(feedback);

            verify(publisher).shutdown();

            verify(publisher)
                    .awaitTermination(10, TimeUnit.SECONDS);
        }
    }
}