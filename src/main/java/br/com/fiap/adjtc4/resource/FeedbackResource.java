package br.com.fiap.adjtc4.resource;

import br.com.fiap.adjtc4.dto.FeedbackRequestDTO;
import br.com.fiap.adjtc4.model.Feedback;
import br.com.fiap.adjtc4.service.FeedbackService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/feedbacks")
@Tag(name = "Feedback", description = "Operations related to student evaluations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class FeedbackResource {

    @Inject
    FeedbackService feedbackService;

    @POST
    @Transactional
    @Operation(summary = "Submit a new feedback", description = "Receives a student evaluation and triggers serverless processes if critical.")
    @APIResponse(responseCode = "201", description = "Feedback created successfully",
            content = @Content(schema = @Schema(implementation = Feedback.class)))
    @APIResponse(responseCode = "400", description = "Invalid input data")
    public Response submitFeedback(@Valid FeedbackRequestDTO dto) {
        Feedback feedback = feedbackService.processFeedback(dto);

        return Response.status(Response.Status.CREATED)
                .entity(feedback)
                .build();
    }

    @GET
    @Operation(
            summary = "List all feedbacks",
            description = "Retrieves all student evaluations from the database for administrative reporting."
    )
    @APIResponse(
            responseCode = "200",
            description = "List of feedbacks retrieved successfully",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(type = SchemaType.ARRAY, implementation = Feedback.class))
    )
    @SecurityRequirement(name = "basicAuth")
    public List<Feedback> getAll() {
        return Feedback.listAll();
    }
}