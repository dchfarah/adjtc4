package br.com.fiap.adjtc4.infrastructure;

import io.quarkus.security.ForbiddenException;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
@ApplicationScoped
public class SecurityConfiguration implements ContainerRequestFilter {

    @Inject
    SecurityIdentity identity;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String path = requestContext.getUriInfo().getPath();
        String method = requestContext.getMethod();
        String normalizedPath = path.startsWith("/") ? path.substring(1) : path;

        if (normalizedPath.equals("feedback") && method.equalsIgnoreCase("POST")) {
            return;
        }

        if (normalizedPath.contains("report") || normalizedPath.equals("feedback")) {
            if (!identity.hasRole("admin")) {
                throw new ForbiddenException("Access denied: Administrator role is necessary.");
            }
        }
    }
}