package br.com.fiap.adjtc4.serverless;

import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.data.BytesCloudEventData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CriticalAlertHandlerTest {

    private CriticalAlertHandler handler;

    @BeforeEach
    void setup() {
        handler = new CriticalAlertHandler();
        handler.sendGridApiKey = "fake-api-key";
        handler.senderEmail = "sender@test.com";
        handler.receiverEmail = "receiver@test.com";
    }

    @Test
    void shouldProcessCloudEventAndSendEmail() throws Exception {
        CloudEvent event = mock(CloudEvent.class);

        byte[] payload =
                """
                {
                  "description":"Critical feedback",
                  "rating":1
                }
                """.getBytes(StandardCharsets.UTF_8);

        when(event.getData())
                .thenReturn(BytesCloudEventData.wrap(payload));

        Response fakeResponse = new Response();
        fakeResponse.setStatusCode(202);

        try (MockedConstruction<SendGrid> mocked =
                     mockConstruction(SendGrid.class,
                             (mock, context) -> {

                                 when(mock.api(any(Request.class)))
                                         .thenReturn(fakeResponse);
                             })) {

            handler.accept(event);

            SendGrid sendGridMock = mocked.constructed().get(0);

            verify(sendGridMock, times(1))
                    .api(any(Request.class));
        }
    }

    @Test
    void shouldHandleSendGridIOExceptionGracefully() throws Exception {
        CloudEvent event = mock(CloudEvent.class);

        byte[] payload =
                """
                {
                  "description":"Critical feedback",
                  "rating":1
                }
                """.getBytes(StandardCharsets.UTF_8);

        when(event.getData())
                .thenReturn(BytesCloudEventData.wrap(payload));

        try (MockedConstruction<SendGrid> mocked =
                     mockConstruction(SendGrid.class,
                             (mock, context) -> {

                                 when(mock.api(any(Request.class)))
                                         .thenThrow(new IOException("SendGrid failure"));
                             })) {

            handler.accept(event);

            SendGrid sendGridMock = mocked.constructed().get(0);

            verify(sendGridMock, times(1))
                    .api(any(Request.class));
        }
    }

    @Test
    void shouldReadCloudEventPayload() throws Exception {
        CloudEvent event = mock(CloudEvent.class);

        String json =
                """
                {
                  "message":"critical event"
                }
                """;

        when(event.getData())
                .thenReturn(
                        BytesCloudEventData.wrap(
                                json.getBytes(StandardCharsets.UTF_8)
                        )
                );

        try (MockedConstruction<SendGrid> mocked =
                     mockConstruction(SendGrid.class,
                             (mock, context) -> {

                                 Response response = new Response();
                                 response.setStatusCode(202);

                                 when(mock.api(any(Request.class)))
                                         .thenReturn(response);
                             })) {

            handler.accept(event);

            verify(event, atLeastOnce())
                    .getData();
        }
    }
}