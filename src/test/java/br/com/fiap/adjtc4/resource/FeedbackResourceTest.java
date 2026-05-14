package br.com.fiap.adjtc4.resource;

import br.com.fiap.adjtc4.dto.FeedbackRequestDTO;
import br.com.fiap.adjtc4.model.Feedback;
import br.com.fiap.adjtc4.model.Urgency;
import br.com.fiap.adjtc4.service.FeedbackService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;

@QuarkusTest
class FeedbackResourceTest {

    @InjectMock
    FeedbackService feedbackService;

    @Test
    void shouldSubmitFeedbackSuccessfully() {
        Feedback feedback = new Feedback();
        feedback.id = 1L;
        feedback.description = "Excellent support";
        feedback.rating = 9;
        feedback.urgency = Urgency.NORMAL;
        feedback.createdAt = OffsetDateTime.now();

        FeedbackRequestDTO dto =
                new FeedbackRequestDTO("Excellent support", 9);
        when(feedbackService.processFeedback(dto))
                .thenReturn(feedback);

        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/feedbacks")
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode())
                .body("id", equalTo(1))
                .body("description", equalTo("Excellent support"))
                .body("rating", equalTo(9))
                .body("urgency", equalTo("NORMAL"));
    }

    @Test
    void shouldReturn400WhenDescriptionIsBlank() {
        String payload = """
                {
                    "description": "",
                    "rating": 5
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/feedbacks")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn400WhenRatingIsInvalid() {
        String payload = """
                {
                    "description": "Test",
                    "rating": 15
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/feedbacks")
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturnAllFeedbacks() {
        Feedback feedback1 = new Feedback();
        feedback1.id = 1L;
        feedback1.description = "Very good";
        feedback1.rating = 10;
        feedback1.urgency = Urgency.NORMAL;
        feedback1.createdAt = OffsetDateTime.now();

        Feedback feedback2 = new Feedback();
        feedback2.id = 2L;
        feedback2.description = "Needs to improve";
        feedback2.rating = 2;
        feedback2.urgency = Urgency.CRITICAL;
        feedback2.createdAt = OffsetDateTime.now();

        io.quarkus.panache.mock.PanacheMock.mock(Feedback.class);

        when(Feedback.listAll())
                .thenReturn(List.of(feedback1, feedback2));

        given()
                .when()
                .get("/feedbacks")
                .then()
                .statusCode(200)
                .body("$.size()", is(2))
                .body("[0].description", equalTo("Very good"))
                .body("[1].urgency", equalTo("CRITICAL"));
    }
}