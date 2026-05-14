package br.com.fiap.adjtc4.resource;

import br.com.fiap.adjtc4.model.Feedback;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Path("/reports")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
@Tag(name = "Reports", description = "Endpoints for feedback analysis and performance metrics")
public class ReportResource {

    @Inject
    ObjectMapper mapper;

    private static final Logger LOGGER = Logger.getLogger(ReportResource.class.getName());

    @GET
    @Path("/weekly")
    @Transactional
    @Operation(
            summary = "Generate weekly feedback report",
            description = "Returns detailed weekly report including total, average rating, count by urgency and daily evolution."
    )
    @APIResponse(
            responseCode = "200",
            description = "Report generated successfully",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            example = """
                                    {
                                      "period": "Last 7 Days",
                                      "summary_total": 42,
                                      "average_rating": 7.85,
                                      "count_by_urgency": {
                                        "CRITICAL": 5,
                                        "NORMAL": 37
                                      },
                                      "count_by_day": [
                                        {"date": "2026-05-08", "quantity": 8},
                                        {"date": "2026-05-09", "quantity": 12}
                                      ]
                                    }
                                    """
                    )
            )
    )
    @SecurityRequirement(name = "basicAuth")
    public Response getWeeklyReport() {
        LOGGER.info("Generating full weekly report via REST...");

        try {
            long total = Feedback.count();
            Double avg = Feedback.find("select avg(f.rating) from Feedback f")
                    .project(Double.class)
                    .firstResult();

            List<Object[]> urgencyStats = Feedback.getEntityManager()
                    .createQuery("SELECT f.urgency, COUNT(f) FROM Feedback f GROUP BY f.urgency", Object[].class)
                    .getResultList();

            List<Object[]> dailyStats = Feedback.getEntityManager()
                    .createQuery("""
                            SELECT CAST(f.createdAt AS date), COUNT(f) 
                            FROM Feedback f 
                            GROUP BY CAST(f.createdAt AS date) 
                            ORDER BY 1
                            """, Object[].class)
                    .getResultList();

            ObjectNode report = mapper.createObjectNode();
            report.put("period", "Last 7 Days");
            report.put("summary_total", total);
            report.put("average_rating", avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0);

            ObjectNode urgencyNode = report.putObject("count_by_urgency");
            urgencyStats.forEach(row ->
                    urgencyNode.put(row[0].toString(), (Long) row[1])
            );

            ArrayNode dailyNode = report.putArray("count_by_day");
            dailyStats.forEach(row -> {
                ObjectNode dayEntry = dailyNode.addObject();
                dayEntry.put("date", row[0].toString());
                dayEntry.put("quantity", (Long) row[1]);
            });

            return Response.ok(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(report))
                    .build();

        } catch (Exception e) {
            LOGGER.severe("Error generating weekly report: " + e.getMessage());
            return Response.serverError()
                    .entity(Map.of("error", "Internal error generating report", "message", e.getMessage()))
                    .build();
        }
    }
}