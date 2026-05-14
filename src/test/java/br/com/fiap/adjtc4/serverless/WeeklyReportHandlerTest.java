package br.com.fiap.adjtc4.serverless;

import br.com.fiap.adjtc4.model.Feedback;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.quarkus.panache.mock.PanacheMock;
import io.quarkus.test.junit.QuarkusTest;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@QuarkusTest
class WeeklyReportHandlerTest {

    @Inject
    WeeklyReportHandler handler;

    @BeforeEach
    void setup() {
        PanacheMock.mock(Feedback.class);
        handler.mapper = new ObjectMapper();
    }

    @Test
    void shouldGenerateWeeklyReportSuccessfully() {
        when(Feedback.count()).thenReturn(10L);

        io.quarkus.hibernate.orm.panache.PanacheQuery<Double> avgQuery =
                mock(io.quarkus.hibernate.orm.panache.PanacheQuery.class);

        when(Feedback.find("select avg(f.rating) from Feedback f"))
                .thenReturn((io.quarkus.hibernate.orm.panache.PanacheQuery) avgQuery);

        when(avgQuery.project(Double.class))
                .thenReturn(avgQuery);

        when(avgQuery.firstResult())
                .thenReturn(8.5);

        EntityManager em = mock(EntityManager.class);

        when(Feedback.getEntityManager())
                .thenReturn(em);

        TypedQuery<Object[]> urgencyQuery = mock(TypedQuery.class);

        when(em.createQuery(
                eq("SELECT f.urgency, COUNT(f) FROM Feedback f GROUP BY f.urgency"),
                eq(Object[].class)
        )).thenReturn(urgencyQuery);

        when(urgencyQuery.getResultList())
                .thenReturn(List.of(
                        new Object[]{"NORMAL", 8L},
                        new Object[]{"CRITICAL", 2L}
                ));

        TypedQuery<Object[]> dailyQuery = mock(TypedQuery.class);

        when(em.createQuery(
                eq("SELECT CAST(f.createdAt AS date), COUNT(f) FROM Feedback f GROUP BY CAST(f.createdAt AS date) ORDER BY 1"),
                eq(Object[].class)
        )).thenReturn(dailyQuery);

        when(dailyQuery.getResultList())
                .thenReturn(List.of(
                        new Object[]{"2026-05-10", 4L},
                        new Object[]{"2026-05-11", 6L}
                ));

        Response response = handler.generateReport();

        assertEquals(200, response.getStatus());

        String json = response.getEntity().toString();

        assertTrue(json.contains("Last 7 Days"));
        assertTrue(json.contains("\"summary_total\" : 10"));
        assertTrue(json.contains("\"average_rating\" : 8.5"));
        assertTrue(json.contains("\"NORMAL\" : 8"));
        assertTrue(json.contains("\"CRITICAL\" : 2"));
    }

    @Test
    void shouldReturnZeroAverageWhenAverageIsNull() {
        when(Feedback.count()).thenReturn(0L);

        io.quarkus.hibernate.orm.panache.PanacheQuery<Double> avgQuery =
                mock(io.quarkus.hibernate.orm.panache.PanacheQuery.class);

        when(Feedback.find("select avg(f.rating) from Feedback f"))
                .thenReturn((io.quarkus.hibernate.orm.panache.PanacheQuery) avgQuery);

        when(avgQuery.project(Double.class))
                .thenReturn(avgQuery);

        when(avgQuery.firstResult())
                .thenReturn(null);

        EntityManager em = mock(EntityManager.class);

        when(Feedback.getEntityManager())
                .thenReturn(em);

        TypedQuery<Object[]> urgencyQuery = mock(TypedQuery.class);
        TypedQuery<Object[]> dailyQuery = mock(TypedQuery.class);

        when(em.createQuery(
                contains("GROUP BY f.urgency"),
                eq(Object[].class)
        )).thenReturn(urgencyQuery);

        when(em.createQuery(
                contains("GROUP BY CAST"),
                eq(Object[].class)
        )).thenReturn(dailyQuery);

        when(urgencyQuery.getResultList())
                .thenReturn(List.of());

        when(dailyQuery.getResultList())
                .thenReturn(List.of());

        Response response = handler.generateReport();

        assertEquals(200, response.getStatus());

        String json = response.getEntity().toString();

        assertTrue(json.contains("\"average_rating\" : 0.0"));
    }

    @Test
    void shouldReturn500WhenExceptionOccurs() {
        when(Feedback.count())
                .thenThrow(new RuntimeException("Database failure"));

        Response response = handler.generateReport();

        assertEquals(500, response.getStatus());

        String body = response.getEntity().toString();

        assertTrue(body.contains("Internal error"));
    }
}