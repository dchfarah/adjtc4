package br.com.fiap.adjtc4.serverless;

import br.com.fiap.adjtc4.model.Feedback;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.logging.Logger;

@Path("/reports")
@ApplicationScoped
public class WeeklyReportHandler {

    @Inject
    ObjectMapper mapper;

    private static final Logger LOGGER = Logger.getLogger(WeeklyReportHandler.class.getName());

    @GET
    @Path("/weekly")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response generateReport() {
        LOGGER.info("Generating full weekly report via REST...");

        try {
            long total = Feedback.count();
            Double avg = Feedback.find("select avg(f.rating) from Feedback f").project(Double.class).firstResult();

            List<Object[]> urgencyStats = Feedback.getEntityManager()
                    .createQuery("SELECT f.urgency, COUNT(f) FROM Feedback f GROUP BY f.urgency", Object[].class)
                    .getResultList();

            List<Object[]> dailyStats = Feedback.getEntityManager()
                    .createQuery("SELECT CAST(f.createdAt AS date), COUNT(f) FROM Feedback f GROUP BY CAST(f.createdAt AS date) ORDER BY 1", Object[].class)
                    .getResultList();

            ObjectNode report = mapper.createObjectNode();
            report.put("period", "Last 7 Days");
            report.put("summary_total", total);
            report.put("average_rating", avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0);

            ObjectNode urgencyNode = report.putObject("count_by_urgency");
            urgencyStats.forEach(row -> urgencyNode.put(row[0].toString(), (Long) row[1]));

            ArrayNode dailyNode = report.putArray("count_by_day");
            dailyStats.forEach(row -> {
                ObjectNode dayEntry = dailyNode.addObject();
                dayEntry.put("date", row[0].toString());
                dayEntry.put("quantity", (Long) row[1]);
            });

            return Response.ok(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(report)).build();
        } catch (Exception e) {
            LOGGER.severe("Error generating report: " + e.getMessage());
            return Response.serverError().entity("{\"error\": \"Internal error\"}").build();
        }
    }
}