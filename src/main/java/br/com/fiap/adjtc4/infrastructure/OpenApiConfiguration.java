package br.com.fiap.adjtc4.infrastructure;

import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.security.SecuritySchemes;

@OpenAPIDefinition(
        info = @Info(
                title = "ADJTC4 API",
                version = "1.0.0-SNAPSHOT",
                description = "API for managing course feedbacks and generating analytical reports."
        ),
        security = @SecurityRequirement(name = "basicAuth")
)
@SecuritySchemes(
        @SecurityScheme(
                securitySchemeName = "basicAuth",
                type = SecuritySchemeType.HTTP,
                scheme = "basic",
                description = "Enter your username and password to access protected resources."
        )
)
public class OpenApiConfiguration extends Application {
}